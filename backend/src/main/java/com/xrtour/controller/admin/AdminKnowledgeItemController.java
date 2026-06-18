package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.dto.KnowledgeItemRequest;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.service.KnowledgeItemService;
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
@RequestMapping("/api/admin/knowledge/items")
public class AdminKnowledgeItemController {
    private final KnowledgeItemService knowledgeItemService;

    public AdminKnowledgeItemController(KnowledgeItemService knowledgeItemService) {
        this.knowledgeItemService = knowledgeItemService;
    }

    @GetMapping
    public Result<PageResult<KnowledgeItem>> list(@RequestParam(defaultValue = "1") long current,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Long categoryId,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String keyword) {
        Page<KnowledgeItem> page = knowledgeItemService.page(new Page<>(current, size), Wrappers.<KnowledgeItem>lambdaQuery()
                .eq(categoryId != null, KnowledgeItem::getCategoryId, categoryId)
                .eq(status != null, KnowledgeItem::getStatus, status)
                .and(StringUtils.hasText(keyword), q -> q.like(KnowledgeItem::getTitle, keyword)
                        .or().like(KnowledgeItem::getSummary, keyword)
                        .or().like(KnowledgeItem::getTags, keyword))
                .orderByDesc(KnowledgeItem::getSort)
                .orderByDesc(KnowledgeItem::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<KnowledgeItem> detail(@PathVariable Long id) {
        return Result.ok(knowledgeItemService.getById(id));
    }

    @PostMapping
    public Result<KnowledgeItem> create(@Valid @RequestBody KnowledgeItemRequest request) {
        return Result.ok(knowledgeItemService.create(request));
    }

    @PutMapping("/{id}")
    public Result<KnowledgeItem> update(@PathVariable Long id, @Valid @RequestBody KnowledgeItemRequest request) {
        return Result.ok(knowledgeItemService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        knowledgeItemService.changeStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        knowledgeItemService.removeById(id);
        return Result.ok();
    }
}
