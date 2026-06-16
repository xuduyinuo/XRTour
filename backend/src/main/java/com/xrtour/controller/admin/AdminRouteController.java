package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.dto.RouteRequest;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;
import com.xrtour.service.TourRouteService;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/routes")
public class AdminRouteController {
    private final TourRouteService routeService;

    public AdminRouteController(TourRouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping
    public Result<PageResult<TourRoute>> list(@RequestParam(defaultValue = "1") long current,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword) {
        Page<TourRoute> page = routeService.page(new Page<>(current, size), Wrappers.<TourRoute>lambdaQuery()
                .eq(status != null, TourRoute::getStatus, status)
                .and(StringUtils.hasText(keyword), q -> q.like(TourRoute::getName, keyword).or().like(TourRoute::getSummary, keyword))
                .orderByDesc(TourRoute::getSort)
                .orderByDesc(TourRoute::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<TourRoute> detail(@PathVariable Long id) {
        return Result.ok(routeService.getById(id));
    }

    @PostMapping
    public Result<TourRoute> create(@Valid @RequestBody RouteRequest request) {
        return Result.ok(routeService.create(request));
    }

    @PutMapping("/{id}")
    public Result<TourRoute> update(@PathVariable Long id, @Valid @RequestBody RouteRequest request) {
        return Result.ok(routeService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        routeService.changeStatus(id, status);
        return Result.ok();
    }

    @GetMapping("/{id}/resources")
    public Result<List<TourResource>> resources(@PathVariable Long id) {
        return Result.ok(routeService.resources(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        routeService.removeById(id);
        return Result.ok();
    }
}
