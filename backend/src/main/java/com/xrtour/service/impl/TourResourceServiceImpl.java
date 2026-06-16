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
        TourResource resource = new TourResource();
        BeanUtils.copyProperties(request, resource);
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
        TourResource updated = new TourResource();
        BeanUtils.copyProperties(request, updated);
        updated.setId(id);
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
}
