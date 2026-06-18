package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_knowledge_embedding")
public class KnowledgeEmbedding extends BaseEntity {
    private Long itemId;
    private String chunkText;
    private String embeddingJson;
    private String embeddingModel;
    private String contentHash;
}
