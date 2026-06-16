package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.dto.ResourceRequest;
import com.xrtour.entity.TourResource;
import com.xrtour.service.TourResourceService;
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

@RestController
@RequestMapping("/api/admin/resources")
public class AdminResourceController {
    private final TourResourceService resourceService;

    public AdminResourceController(TourResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public Result<PageResult<TourResource>> list(@RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) String resourceType,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword) {
        Page<TourResource> page = resourceService.page(new Page<>(current, size), Wrappers.<TourResource>lambdaQuery()
                .eq(categoryId != null, TourResource::getCategoryId, categoryId)
                .eq(StringUtils.hasText(resourceType), TourResource::getResourceType, resourceType)
                .eq(status != null, TourResource::getStatus, status)
                .and(StringUtils.hasText(keyword), q -> q.like(TourResource::getName, keyword).or().like(TourResource::getSummary, keyword))
                .orderByDesc(TourResource::getSort)
                .orderByDesc(TourResource::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<TourResource> detail(@PathVariable Long id) {
        return Result.ok(resourceService.getById(id));
    }

    @PostMapping
    public Result<TourResource> create(@Valid @RequestBody ResourceRequest request) {
        return Result.ok(resourceService.create(request));
    }

    @PutMapping("/{id}")
    public Result<TourResource> update(@PathVariable Long id, @Valid @RequestBody ResourceRequest request) {
        return Result.ok(resourceService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        resourceService.changeStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resourceService.removeById(id);
        return Result.ok();
    }
}
