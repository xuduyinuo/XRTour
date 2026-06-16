package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.dto.NoticeRequest;
import com.xrtour.entity.Notice;
import com.xrtour.service.NoticeService;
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
@RequestMapping("/api/admin/notices")
public class AdminNoticeController {
    private final NoticeService noticeService;

    public AdminNoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    public Result<PageResult<Notice>> list(@RequestParam(defaultValue = "1") long current,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(required = false) String keyword) {
        Page<Notice> page = noticeService.page(new Page<>(current, size), Wrappers.<Notice>lambdaQuery()
                .eq(status != null, Notice::getStatus, status)
                .and(StringUtils.hasText(keyword), query -> query.like(Notice::getTitle, keyword).or().like(Notice::getContent, keyword))
                .orderByAsc(Notice::getSort)
                .orderByDesc(Notice::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @PostMapping
    public Result<Notice> create(@Valid @RequestBody NoticeRequest request) {
        return Result.ok(noticeService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Notice> update(@PathVariable Long id, @Valid @RequestBody NoticeRequest request) {
        return Result.ok(noticeService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        noticeService.changeStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.ok();
    }
}
