package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.ResourceRequest;
import com.xrtour.entity.TourResource;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.TourResourceMapper;
import com.xrtour.service.TourResourceService;
import com.xrtour.service.UploadService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class TourResourceServiceImpl extends ServiceImpl<TourResourceMapper, TourResource> implements TourResourceService {
    private final UploadService uploadService;

    public TourResourceServiceImpl(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @Override
    public TourResource create(ResourceRequest request) {
        assertNameUnique(request.getName(), null);
        TourResource resource = new TourResource();
        BeanUtils.copyProperties(request, resource);
        resource.setName(request.getName().trim());
        resource.setViewCount(0L);
        resource.setStatus(resource.getStatus() == null ? 1 : resource.getStatus());
        resource.setSort(resource.getSort() == null ? 0 : resource.getSort());
        save(resource);
        persistImages(request);
        return resource;
    }

    @Override
    public TourResource update(Long id, ResourceRequest request) {
        TourResource resource = getById(id);
        if (resource == null) {
            throw new BizException("文旅资源不存在");
        }
        assertNameUnique(request.getName(), id);
        TourResource updated = new TourResource();
        BeanUtils.copyProperties(request, updated);
        updated.setId(id);
        updated.setName(request.getName().trim());
        updateById(updated);
        persistImages(request);
        return getById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        TourResource resource = getById(id);
        if (resource == null) {
            throw new BizException("文旅资源不存在");
        }
        resource.setStatus(status);
        updateById(resource);
    }

    @Override
    public TourResource publicDetail(Long id) {
        TourResource resource = getOne(Wrappers.<TourResource>lambdaQuery()
                .eq(TourResource::getId, id)
                .eq(TourResource::getStatus, 1));
        if (resource == null) {
            throw new BizException(404, "文旅资源不存在或未启用");
        }
        resource.setViewCount(resource.getViewCount() == null ? 1 : resource.getViewCount() + 1);
        updateById(resource);
        return resource;
    }

    private void persistImages(ResourceRequest request) {
        uploadService.markPersistent(Collections.singletonList(request.getCoverImage()));
        uploadService.markPersistent(request.getImageUrls());
    }

    private void assertNameUnique(String name, Long ignoreId) {
        String value = name == null ? "" : name.trim();
        if (value.isEmpty()) {
            return;
        }
        Long count = count(Wrappers.<TourResource>lambdaQuery()
                .eq(TourResource::getName, value)
                .ne(ignoreId != null, TourResource::getId, ignoreId));
        if (count > 0) {
            throw new BizException("文旅资源名称已存在");
        }
    }
}
