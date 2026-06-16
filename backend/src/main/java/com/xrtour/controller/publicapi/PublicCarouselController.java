package com.xrtour.controller.publicapi;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.common.Result;
import com.xrtour.entity.Carousel;
import com.xrtour.service.CarouselService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/carousels")
public class PublicCarouselController {
    private final CarouselService carouselService;

    public PublicCarouselController(CarouselService carouselService) {
        this.carouselService = carouselService;
    }

    @GetMapping
    public Result<List<Carousel>> list() {
        return Result.ok(carouselService.list(Wrappers.<Carousel>lambdaQuery()
                .eq(Carousel::getStatus, 1)
                .orderByAsc(Carousel::getSort)
                .orderByDesc(Carousel::getCreateTime)));
    }
}
