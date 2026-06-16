package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.dto.NoticeRequest;
import com.xrtour.entity.Notice;

public interface NoticeService extends IService<Notice> {
    Notice create(NoticeRequest request);

    Notice update(Long id, NoticeRequest request);

    void changeStatus(Long id, Integer status);
}
