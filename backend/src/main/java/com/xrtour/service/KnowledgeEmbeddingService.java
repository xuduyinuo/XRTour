package com.xrtour.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xrtour.entity.KnowledgeEmbedding;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.rag.KnowledgeMatch;

import java.util.List;

public interface KnowledgeEmbeddingService extends IService<KnowledgeEmbedding> {
    int rebuild();

    List<KnowledgeMatch> search(String question, int limit);

    List<KnowledgeItem> matchedItems(String question, int limit);
}
