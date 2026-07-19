package com.xrtour.controller.publicapi;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.exception.BizException;
import com.xrtour.service.KnowledgeItemService;
import com.xrtour.service.KnowledgeGraphService;
import com.xrtour.service.KnowledgeRelationService;
import com.xrtour.vo.KnowledgeGraphVO;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/knowledge")
public class PublicKnowledgeController {
    private final KnowledgeItemService knowledgeItemService;
    private final KnowledgeRelationService knowledgeRelationService;
    private final KnowledgeGraphService knowledgeGraphService;

    public PublicKnowledgeController(KnowledgeItemService knowledgeItemService,
                                     KnowledgeRelationService knowledgeRelationService,
                                     KnowledgeGraphService knowledgeGraphService) {
        this.knowledgeItemService = knowledgeItemService;
        this.knowledgeRelationService = knowledgeRelationService;
        this.knowledgeGraphService = knowledgeGraphService;
    }

    @GetMapping("/items")
    public Result<PageResult<KnowledgeItem>> list(@RequestParam(defaultValue = "1") long current,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Long categoryId,
                                                  @RequestParam(required = false) String keyword) {
        Page<KnowledgeItem> page = knowledgeItemService.page(new Page<>(current, size), Wrappers.<KnowledgeItem>lambdaQuery()
                .eq(KnowledgeItem::getStatus, 1)
                .eq(categoryId != null, KnowledgeItem::getCategoryId, categoryId)
                .and(StringUtils.hasText(keyword), q -> q.like(KnowledgeItem::getTitle, keyword)
                        .or().like(KnowledgeItem::getSummary, keyword)
                        .or().like(KnowledgeItem::getTags, keyword))
                .orderByDesc(KnowledgeItem::getSort)
                .orderByDesc(KnowledgeItem::getCreateTime));
        return Result.ok(PageResult.of(page));
    }

    @GetMapping("/items/{id}")
    public Result<KnowledgeItem> detail(@PathVariable Long id) {
        KnowledgeItem item = knowledgeItemService.getOne(Wrappers.<KnowledgeItem>lambdaQuery()
                .eq(KnowledgeItem::getId, id)
                .eq(KnowledgeItem::getStatus, 1));
        if (item == null) {
            throw new BizException(404, "知识条目不存在或未启用");
        }
        return Result.ok(item);
    }

    @GetMapping("/graph")
    public Result<List<KnowledgeRelation>> graph(@RequestParam Long itemId) {
        return Result.ok(knowledgeRelationService.list(Wrappers.<KnowledgeRelation>lambdaQuery()
                .eq(KnowledgeRelation::getStatus, 1)
                .and(q -> q.eq(KnowledgeRelation::getSourceItemId, itemId).or().eq(KnowledgeRelation::getTargetItemId, itemId))
                .orderByAsc(KnowledgeRelation::getSort)));
    }

    @GetMapping("/graph/full")
    public Result<KnowledgeGraphVO> fullGraph(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String itemType,
                                              @RequestParam(required = false) String relationType) {
        return Result.ok(knowledgeGraphService.graph(true, keyword, itemType, relationType));
    }
}
