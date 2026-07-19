package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.service.KnowledgeGraphService;
import com.xrtour.service.KnowledgeItemService;
import com.xrtour.service.KnowledgeRelationService;
import com.xrtour.vo.KnowledgeGraphVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeGraphServiceImpl implements KnowledgeGraphService {
    private final KnowledgeItemService knowledgeItemService;
    private final KnowledgeRelationService knowledgeRelationService;

    public KnowledgeGraphServiceImpl(KnowledgeItemService knowledgeItemService, KnowledgeRelationService knowledgeRelationService) {
        this.knowledgeItemService = knowledgeItemService;
        this.knowledgeRelationService = knowledgeRelationService;
    }

    @Override
    public KnowledgeGraphVO graph(boolean enabledOnly, String keyword, String itemType, String relationType) {
        List<KnowledgeItem> items = knowledgeItemService.list(Wrappers.<KnowledgeItem>lambdaQuery()
                .orderByDesc(KnowledgeItem::getSort)
                .orderByDesc(KnowledgeItem::getCreateTime));
        List<KnowledgeRelation> relations = knowledgeRelationService.list(Wrappers.<KnowledgeRelation>lambdaQuery()
                .orderByAsc(KnowledgeRelation::getSort)
                .orderByDesc(KnowledgeRelation::getCreateTime));
        return KnowledgeGraphAssembler.assemble(items, relations, enabledOnly, keyword, itemType, relationType);
    }
}
