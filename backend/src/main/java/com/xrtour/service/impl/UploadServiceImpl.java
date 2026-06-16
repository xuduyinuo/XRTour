package com.xrtour.service.impl;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.region.Region;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.config.CosProperties;
import com.xrtour.entity.UploadFileRecord;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.UploadFileRecordMapper;
import com.xrtour.service.UploadService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class UploadServiceImpl implements UploadService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final String STATUS_TEMP = "TEMP";
    private static final String STATUS_PERSISTENT = "PERSISTENT";
    private final CosProperties properties;
    private final UploadFileRecordMapper uploadFileRecordMapper;

    public UploadServiceImpl(CosProperties properties, UploadFileRecordMapper uploadFileRecordMapper) {
        this.properties = properties;
        this.uploadFileRecordMapper = uploadFileRecordMapper;
    }

    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择上传文件");
        }
        long limit = properties.getMaxSizeMb() * 1024 * 1024;
        if (file.getSize() > limit) {
            throw new BizException("文件大小不能超过 " + properties.getMaxSizeMb() + "MB");
        }
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BizException("仅支持 jpg、jpeg、png、webp 图片");
        }
        if (!StringUtils.hasText(properties.getSecretId()) || !StringUtils.hasText(properties.getSecretKey())) {
            throw new BizException("腾讯云 COS 密钥未配置");
        }
        String key = "temp/uploads/" + UUID.randomUUID() + "." + extension.toLowerCase();
        COSClient client = cosClient();
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            client.putObject(properties.getBucket(), key, file.getInputStream(), metadata);
            String url = properties.getDomain().replaceAll("/$", "") + "/" + key;
            UploadFileRecord record = new UploadFileRecord();
            record.setUrl(url);
            record.setObjectKey(key);
            record.setStatus(STATUS_TEMP);
            uploadFileRecordMapper.insert(record);
            return url;
        } catch (IOException ex) {
            throw new BizException("上传失败：" + ex.getMessage());
        } finally {
            client.shutdown();
        }
    }

    @Override
    public void markPersistent(Collection<String> urls) {
        normalize(urls).forEach(url -> {
            UploadFileRecord record = uploadFileRecordMapper.selectOne(Wrappers.<UploadFileRecord>lambdaQuery().eq(UploadFileRecord::getUrl, url));
            if (record != null && STATUS_TEMP.equals(record.getStatus())) {
                record.setStatus(STATUS_PERSISTENT);
                uploadFileRecordMapper.updateById(record);
            }
        });
    }

    @Override
    public void markPersistent(String urls) {
        markPersistent(splitUrls(urls));
    }

    @Override
    public void releaseTemp(Collection<String> urls) {
        normalize(urls).forEach(url -> {
            UploadFileRecord record = uploadFileRecordMapper.selectOne(Wrappers.<UploadFileRecord>lambdaQuery()
                    .eq(UploadFileRecord::getUrl, url)
                    .eq(UploadFileRecord::getStatus, STATUS_TEMP));
            if (record != null) {
                deleteObject(record.getObjectKey());
                uploadFileRecordMapper.deleteById(record.getId());
            }
        });
    }

    @Override
    @Scheduled(fixedDelay = 60 * 60 * 1000L)
    public void cleanupExpiredTempFiles() {
        List<UploadFileRecord> expired = uploadFileRecordMapper.selectList(Wrappers.<UploadFileRecord>lambdaQuery()
                .eq(UploadFileRecord::getStatus, STATUS_TEMP)
                .lt(UploadFileRecord::getCreateTime, LocalDateTime.now().minusHours(24)));
        expired.forEach(record -> {
            deleteObject(record.getObjectKey());
            uploadFileRecordMapper.deleteById(record.getId());
        });
    }

    private COSClient cosClient() {
        COSCredentials credentials = new BasicCOSCredentials(properties.getSecretId(), properties.getSecretKey());
        return new COSClient(credentials, new ClientConfig(new Region(properties.getRegion())));
    }

    private void deleteObject(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        COSClient client = cosClient();
        try {
            client.deleteObject(properties.getBucket(), key);
        } finally {
            client.shutdown();
        }
    }

    private Collection<String> splitUrls(String urls) {
        if (!StringUtils.hasText(urls)) {
            return List.of();
        }
        return Arrays.asList(urls.split(","));
    }

    private List<String> normalize(Collection<String> urls) {
        if (urls == null) {
            return List.of();
        }
        return urls.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .toList();
    }
}
