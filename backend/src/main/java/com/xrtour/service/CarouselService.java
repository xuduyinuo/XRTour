package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.dto.CarouselRequest;
import com.xrtour.entity.Carousel;

public interface CarouselService extends IService<Carousel> {
    Carousel create(CarouselRequest request);

    Carousel update(Long id, CarouselRequest request);

    void changeStatus(Long id, Integer status);
}
