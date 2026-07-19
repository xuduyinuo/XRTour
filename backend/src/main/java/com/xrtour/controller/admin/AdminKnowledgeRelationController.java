package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.common.Result;
import com.xrtour.dto.KnowledgeRelationRequest;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.service.KnowledgeRelationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/knowledge/relations")
public class AdminKnowledgeRelationController {
    private final KnowledgeRelationService knowledgeRelationService;

    public AdminKnowledgeRelationController(KnowledgeRelationService knowledgeRelationService) {
        this.knowledgeRelationService = knowledgeRelationService;
    }

    @GetMapping
    public Result<List<KnowledgeRelation>> list(@RequestParam(required = false) Long itemId) {
        return Result.ok(knowledgeRelationService.list(Wrappers.<KnowledgeRelation>lambdaQuery()
                .and(itemId != null, q -> q.eq(KnowledgeRelation::getSourceItemId, itemId).or().eq(KnowledgeRelation::getTargetItemId, itemId))
                .orderByAsc(KnowledgeRelation::getSort)
                .orderByDesc(KnowledgeRelation::getCreateTime)));
    }

    @PostMapping
    public Result<KnowledgeRelation> create(@Valid @RequestBody KnowledgeRelationRequest request) {
        return Result.ok(knowledgeRelationService.create(request));
    }

    @PutMapping("/{id}")
    public Result<KnowledgeRelation> update(@PathVariable Long id, @Valid @RequestBody KnowledgeRelationRequest request) {
        return Result.ok(knowledgeRelationService.update(id, request));
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        knowledgeRelationService.changeStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        knowledgeRelationService.removeById(id);
        return Result.ok();
    }
}
