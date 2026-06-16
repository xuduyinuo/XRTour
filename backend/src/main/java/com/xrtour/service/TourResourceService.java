package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.dto.ResourceRequest;
import com.xrtour.entity.TourResource;

public interface TourResourceService extends IService<TourResource> {
    TourResource create(ResourceRequest request);

    TourResource update(Long id, ResourceRequest request);

    void changeStatus(Long id, Integer status);

    TourResource publicDetail(Long id);
}
