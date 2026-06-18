package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.dto.KnowledgeItemRequest;
import com.xrtour.entity.KnowledgeItem;

public interface KnowledgeItemService extends IService<KnowledgeItem> {
    KnowledgeItem create(KnowledgeItemRequest request);

    KnowledgeItem update(Long id, KnowledgeItemRequest request);

    void changeStatus(Long id, Integer status);
}
