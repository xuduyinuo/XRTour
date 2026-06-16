package com.xrtour.controller.publicapi;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.entity.TourResource;
import com.xrtour.service.TourResourceService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/resources")
public class PublicResourceController {
    private final TourResourceService resourceService;

    public PublicResourceController(TourResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public Result<PageResult<TourResource>> list(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) String keyword) {
        Page<TourResource> page = resourceService.page(new Page<>(current, size), Wrappers.<TourResource>lambdaQuery()
                .eq(TourResource::getStatus, 1)
                .eq(categoryId != null, TourResource::getCategoryId, categoryId)
                .and(StringUtils.hasText(keyword), q -> q.like(TourResource::getName, keyword).or().like(TourResource::getSummary, keyword))
                .orderByDesc(TourResource::getSort)
                .orderByDesc(TourResource::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<TourResource> detail(@PathVariable Long id) {
        return Result.ok(resourceService.publicDetail(id));
    }
}
