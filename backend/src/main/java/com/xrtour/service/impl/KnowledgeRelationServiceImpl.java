package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.KnowledgeRelationRequest;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.mapper.KnowledgeRelationMapper;
import com.xrtour.service.KnowledgeRelationService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeRelationServiceImpl extends ServiceImpl<KnowledgeRelationMapper, KnowledgeRelation> implements KnowledgeRelationService {
    @Override
    public KnowledgeRelation create(KnowledgeRelationRequest request) {
        KnowledgeRelation relation = new KnowledgeRelation();
        BeanUtils.copyProperties(request, relation);
        relation.setRelationType(relation.getRelationType() == null ? "RELATED" : relation.getRelationType());
        relation.setRelationLabel(relation.getRelationLabel() == null ? "相关" : relation.getRelationLabel());
        relation.setStatus(relation.getStatus() == null ? 1 : relation.getStatus());
        relation.setSort(relation.getSort() == null ? 0 : relation.getSort());
        save(relation);
        return relation;
    }
}
