package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.config.AiProperties;
import com.xrtour.entity.KnowledgeEmbedding;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.KnowledgeEmbeddingMapper;
import com.xrtour.rag.KeywordScorer;
import com.xrtour.rag.KnowledgeMatch;
import com.xrtour.rag.VectorMath;
import com.xrtour.service.KnowledgeEmbeddingService;
import com.xrtour.service.KnowledgeItemService;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

@Service
public class KnowledgeEmbeddingServiceImpl extends ServiceImpl<KnowledgeEmbeddingMapper, KnowledgeEmbedding> implements KnowledgeEmbeddingService {
    private final KnowledgeItemService knowledgeItemService;
    private final ObjectProvider<EmbeddingModel> embeddingModelProvider;
    private final AiProperties aiProperties;

    public KnowledgeEmbeddingServiceImpl(KnowledgeItemService knowledgeItemService,
                                         ObjectProvider<EmbeddingModel> embeddingModelProvider,
                                         AiProperties aiProperties) {
        this.knowledgeItemService = knowledgeItemService;
        this.embeddingModelProvider = embeddingModelProvider;
        this.aiProperties = aiProperties;
    }

    @Override
    public int rebuild() {
        EmbeddingModel embeddingModel = embeddingModelProvider.getIfAvailable();
        if (embeddingModel == null) {
            throw new BizException("未配置百炼 Embedding 模型，请设置 BAILIAN_API_KEY");
        }
        List<KnowledgeItem> items = enabledItems();
        int count = 0;
        for (KnowledgeItem item : items) {
            String chunk = chunk(item);
            if (!StringUtils.hasText(chunk)) {
                continue;
            }
            remove(Wrappers.<KnowledgeEmbedding>lambdaQuery().eq(KnowledgeEmbedding::getItemId, item.getId()));
            KnowledgeEmbedding embedding = new KnowledgeEmbedding();
            embedding.setItemId(item.getId());
            embedding.setChunkText(chunk);
            embedding.setEmbeddingJson(VectorMath.toJson(embeddingModel.embed(chunk)));
            embedding.setEmbeddingModel(aiProperties.getEmbeddingModel());
            embedding.setContentHash(DigestUtils.md5DigestAsHex(chunk.getBytes(StandardCharsets.UTF_8)));
            save(embedding);
            count++;
        }
        return count;
    }

    @Override
    public List<KnowledgeMatch> search(String question, int limit) {
        EmbeddingModel embeddingModel = embeddingModelProvider.getIfAvailable();
        List<KnowledgeEmbedding> embeddings = list();
        if (embeddingModel != null && !embeddings.isEmpty()) {
            float[] vector = embeddingModel.embed(question);
            double[] queryVector = new double[vector.length];
            for (int i = 0; i < vector.length; i++) {
                queryVector[i] = vector[i];
            }
            return VectorMath.rankByCosine(embeddings, queryVector, limit);
        }
        return fallbackKeywordSearch(question, limit);
    }

    @Override
    public List<KnowledgeItem> matchedItems(String question, int limit) {
        List<Long> ids = search(question, limit).stream()
                .map(KnowledgeMatch::getItemId)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return fallbackKeywordItems(question, limit);
        }
        List<KnowledgeItem> items = knowledgeItemService.listByIds(ids);
        return ids.stream()
                .map(id -> items.stream().filter(item -> id.equals(item.getId())).findFirst().orElse(null))
                .filter(item -> item != null && Integer.valueOf(1).equals(item.getStatus()))
                .toList();
    }

    private List<KnowledgeMatch> fallbackKeywordSearch(String question, int limit) {
        return fallbackKeywordItems(question, limit).stream()
                .map(item -> new KnowledgeMatch(item.getId(), chunk(item), keywordScore(item, question)))
                .sorted(Comparator.comparing(KnowledgeMatch::getScore).reversed())
                .limit(limit)
                .toList();
    }

    private List<KnowledgeItem> fallbackKeywordItems(String question, int limit) {
        String keyword = question == null ? "" : question.trim();
        if (!StringUtils.hasText(keyword)) {
            return enabledItems().stream().limit(limit).toList();
        }
        return enabledItems().stream()
                .filter(item -> KeywordScorer.score(chunk(item), keyword) > 0)
                .sorted(Comparator.comparingDouble((KnowledgeItem item) -> KeywordScorer.score(chunk(item), keyword)).reversed())
                .limit(limit)
                .toList();
    }

    private double keywordScore(KnowledgeItem item, String question) {
        return KeywordScorer.score(chunk(item), question);
    }

    private List<KnowledgeItem> enabledItems() {
        return knowledgeItemService.list(Wrappers.<KnowledgeItem>lambdaQuery()
                .eq(KnowledgeItem::getStatus, 1)
                .orderByDesc(KnowledgeItem::getSort)
                .orderByDesc(KnowledgeItem::getCreateTime));
    }

    private String chunk(KnowledgeItem item) {
        return String.join("\n",
                safe(item.getTitle()),
                safe(item.getSummary()),
                safe(item.getContent()),
                safe(item.getCulturalMeaning()),
                safe(item.getTourismValue()),
                safe(item.getTags()),
                safe(item.getSourceName()));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
