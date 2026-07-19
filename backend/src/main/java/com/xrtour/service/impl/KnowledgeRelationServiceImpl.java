package com.xrtour.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.KnowledgeRelationRequest;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.exception.BizException;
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
        applyDefaults(relation);
        save(relation);
        return relation;
    }

    @Override
    public KnowledgeRelation update(Long id, KnowledgeRelationRequest request) {
        if (getById(id) == null) {
            throw new BizException("知识关系不存在");
        }
        KnowledgeRelation relation = new KnowledgeRelation();
        BeanUtils.copyProperties(request, relation);
        relation.setId(id);
        applyDefaults(relation);
        updateById(relation);
        return getById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        KnowledgeRelation relation = getById(id);
        if (relation == null) {
            throw new BizException("知识关系不存在");
        }
        relation.setStatus(status);
        updateById(relation);
    }

    private void applyDefaults(KnowledgeRelation relation) {
        relation.setRelationType(relation.getRelationType() == null ? "RELATED" : relation.getRelationType());
        relation.setRelationLabel(relation.getRelationLabel() == null ? "相关" : relation.getRelationLabel());
        relation.setStatus(relation.getStatus() == null ? 1 : relation.getStatus());
        relation.setSort(relation.getSort() == null ? 0 : relation.getSort());
    }
}
