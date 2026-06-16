package com.xrtour.controller.publicapi;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.common.Result;
import com.xrtour.entity.Notice;
import com.xrtour.service.NoticeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/notices")
public class PublicNoticeController {
    private final NoticeService noticeService;

    public PublicNoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    public Result<List<Notice>> list() {
        return Result.ok(noticeService.list(Wrappers.<Notice>lambdaQuery()
                .eq(Notice::getStatus, 1)
                .orderByAsc(Notice::getSort)
                .orderByDesc(Notice::getCreateTime)));
    }
}
