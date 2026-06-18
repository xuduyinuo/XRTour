package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.RouteRequest;
import com.xrtour.entity.RouteResource;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.RouteResourceMapper;
import com.xrtour.mapper.TourResourceMapper;
import com.xrtour.mapper.TourRouteMapper;
import com.xrtour.service.TourRouteService;
import com.xrtour.service.UploadService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class TourRouteServiceImpl extends ServiceImpl<TourRouteMapper, TourRoute> implements TourRouteService {
    private final RouteResourceMapper routeResourceMapper;
    private final TourResourceMapper tourResourceMapper;
    private final UploadService uploadService;

    public TourRouteServiceImpl(RouteResourceMapper routeResourceMapper, TourResourceMapper tourResourceMapper, UploadService uploadService) {
        this.routeResourceMapper = routeResourceMapper;
        this.tourResourceMapper = tourResourceMapper;
        this.uploadService = uploadService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TourRoute create(RouteRequest request) {
        assertNameUnique(request.getName(), null);
        TourRoute route = new TourRoute();
        BeanUtils.copyProperties(request, route);
        route.setName(request.getName().trim());
        route.setStatus(route.getStatus() == null ? 1 : route.getStatus());
        route.setSort(route.getSort() == null ? 0 : route.getSort());
        save(route);
        bindResources(route.getId(), request.getResourceIds());
        uploadService.markPersistent(Collections.singletonList(request.getCoverImage()));
        return route;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TourRoute update(Long id, RouteRequest request) {
        TourRoute route = getById(id);
        if (route == null) {
            throw new BizException("旅游路线不存在");
        }
        assertNameUnique(request.getName(), id);
        TourRoute updated = new TourRoute();
        BeanUtils.copyProperties(request, updated);
        updated.setId(id);
        updated.setName(request.getName().trim());
        updateById(updated);
        routeResourceMapper.delete(Wrappers.<RouteResource>lambdaQuery().eq(RouteResource::getRouteId, id));
        bindResources(id, request.getResourceIds());
        uploadService.markPersistent(Collections.singletonList(request.getCoverImage()));
        return getById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        TourRoute route = getById(id);
        if (route == null) {
            throw new BizException("旅游路线不存在");
        }
        route.setStatus(status);
        updateById(route);
    }

    @Override
    public List<TourResource> resources(Long routeId) {
        List<Long> resourceIds = routeResourceMapper.selectList(Wrappers.<RouteResource>lambdaQuery()
                        .eq(RouteResource::getRouteId, routeId)
                        .orderByAsc(RouteResource::getSort))
                .stream()
                .map(RouteResource::getResourceId)
                .toList();
        if (resourceIds.isEmpty()) {
            return Collections.emptyList();
        }
        return tourResourceMapper.selectBatchIds(resourceIds);
    }

    private void bindResources(Long routeId, List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return;
        }
        for (int i = 0; i < resourceIds.size(); i++) {
            RouteResource relation = new RouteResource();
            relation.setRouteId(routeId);
            relation.setResourceId(resourceIds.get(i));
            relation.setSort(i);
            routeResourceMapper.insert(relation);
        }
    }

    private void assertNameUnique(String name, Long ignoreId) {
        String value = name == null ? "" : name.trim();
        if (value.isEmpty()) {
            return;
        }
        Long count = count(Wrappers.<TourRoute>lambdaQuery()
                .eq(TourRoute::getName, value)
                .ne(ignoreId != null, TourRoute::getId, ignoreId));
        if (count > 0) {
            throw new BizException("旅游路线名称已存在");
        }
    }
}
