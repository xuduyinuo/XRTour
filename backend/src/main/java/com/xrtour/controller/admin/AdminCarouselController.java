package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.dto.CarouselRequest;
import com.xrtour.entity.Carousel;
import com.xrtour.service.CarouselService;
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
@RequestMapping("/api/admin/carousels")
public class AdminCarouselController {
    private final CarouselService carouselService;

    public AdminCarouselController(CarouselService carouselService) {
        this.carouselService = carouselService;
    }

    @GetMapping
    public Result<PageResult<Carousel>> list(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String keyword) {
        Page<Carousel> page = carouselService.page(new Page<>(current, size), Wrappers.<Carousel>lambdaQuery()
                .eq(status != null, Carousel::getStatus, status)
                .and(StringUtils.hasText(keyword), q -> q.like(Carousel::getTitle, keyword).or().like(Carousel::getSubtitle, keyword))
                .orderByAsc(Carousel::getSort)
                .orderByDesc(Carousel::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @PostMapping
    public Result<Carousel> create(@Valid @RequestBody CarouselRequest request) {
        return Result.ok(carouselService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Carousel> update(@PathVariable Long id, @Valid @RequestBody CarouselRequest request) {
        return Result.ok(carouselService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        carouselService.changeStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        carouselService.removeById(id);
        return Result.ok();
    }
}
