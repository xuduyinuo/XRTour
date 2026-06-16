package com.xrtour.controller.publicapi;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;
import com.xrtour.exception.BizException;
import com.xrtour.service.TourRouteService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/routes")
public class PublicRouteController {
    private final TourRouteService routeService;

    public PublicRouteController(TourRouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping
    public Result<PageResult<TourRoute>> list(@RequestParam(defaultValue = "1") long current,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String keyword) {
        Page<TourRoute> page = routeService.page(new Page<>(current, size), Wrappers.<TourRoute>lambdaQuery()
                .eq(TourRoute::getStatus, 1)
                .and(StringUtils.hasText(keyword), query -> query
                        .like(TourRoute::getName, keyword)
                        .or()
                        .like(TourRoute::getTheme, keyword)
                        .or()
                        .like(TourRoute::getSummary, keyword))
                .orderByDesc(TourRoute::getSort)
                .orderByDesc(TourRoute::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<TourRoute> detail(@PathVariable Long id) {
        TourRoute route = routeService.getOne(Wrappers.<TourRoute>lambdaQuery().eq(TourRoute::getId, id).eq(TourRoute::getStatus, 1));
        if (route == null) {
            throw new BizException(404, "旅游路线不存在或未启用");
        }
        return Result.ok(route);
    }

    @GetMapping("/{id}/resources")
    public Result<List<TourResource>> resources(@PathVariable Long id) {
        return Result.ok(routeService.resources(id));
    }
}
