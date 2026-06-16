package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.NoticeRequest;
import com.xrtour.entity.Notice;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.NoticeMapper;
import com.xrtour.service.NoticeService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
    @Override
    public Notice create(NoticeRequest request) {
        Notice notice = new Notice();
        BeanUtils.copyProperties(request, notice);
        notice.setSort(notice.getSort() == null ? 0 : notice.getSort());
        notice.setStatus(notice.getStatus() == null ? 1 : notice.getStatus());
        save(notice);
        return notice;
    }

    @Override
    public Notice update(Long id, NoticeRequest request) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new BizException("通知不存在");
        }
        Notice updated = new Notice();
        BeanUtils.copyProperties(request, updated);
        updated.setId(id);
        updateById(updated);
        return getById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new BizException("通知不存在");
        }
        notice.setStatus(status);
        updateById(notice);
    }
}
