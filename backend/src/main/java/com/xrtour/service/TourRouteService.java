package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.dto.RouteRequest;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;

import java.util.List;

public interface TourRouteService extends IService<TourRoute> {
    TourRoute create(RouteRequest request);

    TourRoute update(Long id, RouteRequest request);

    void changeStatus(Long id, Integer status);

    List<TourResource> resources(Long routeId);
}
