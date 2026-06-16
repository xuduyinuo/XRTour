package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.CarouselRequest;
import com.xrtour.entity.Carousel;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.CarouselMapper;
import com.xrtour.service.CarouselService;
import com.xrtour.service.UploadService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CarouselServiceImpl extends ServiceImpl<CarouselMapper, Carousel> implements CarouselService {
    private final UploadService uploadService;

    public CarouselServiceImpl(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @Override
    public Carousel create(CarouselRequest request) {
        Carousel carousel = new Carousel();
        BeanUtils.copyProperties(request, carousel);
        carousel.setLinkType(carousel.getLinkType() == null ? "RESOURCE" : carousel.getLinkType());
        carousel.setStatus(carousel.getStatus() == null ? 1 : carousel.getStatus());
        carousel.setSort(carousel.getSort() == null ? 0 : carousel.getSort());
        save(carousel);
        uploadService.markPersistent(Collections.singletonList(request.getImageUrl()));
        return carousel;
    }

    @Override
    public Carousel update(Long id, CarouselRequest request) {
        Carousel carousel = getById(id);
        if (carousel == null) {
            throw new BizException("轮播图不存在");
        }
        Carousel updated = new Carousel();
        BeanUtils.copyProperties(request, updated);
        updated.setId(id);
        updateById(updated);
        uploadService.markPersistent(Collections.singletonList(request.getImageUrl()));
        return getById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Carousel carousel = getById(id);
        if (carousel == null) {
            throw new BizException("轮播图不存在");
        }
        carousel.setStatus(status);
        updateById(carousel);
    }
}
