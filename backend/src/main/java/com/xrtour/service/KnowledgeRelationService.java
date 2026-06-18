package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.dto.KnowledgeRelationRequest;
import com.xrtour.entity.KnowledgeRelation;

public interface KnowledgeRelationService extends IService<KnowledgeRelation> {
    KnowledgeRelation create(KnowledgeRelationRequest request);
}
