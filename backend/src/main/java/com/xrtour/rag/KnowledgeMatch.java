package com.xrtour.rag;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class KnowledgeMatch {
    private Long itemId;
    private String chunkText;
    private double score;
}
