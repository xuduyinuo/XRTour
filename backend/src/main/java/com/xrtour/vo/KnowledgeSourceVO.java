package com.xrtour.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class KnowledgeSourceVO {
    private Long id;
    private String title;
    private Long resourceId;
    private String summary;
    private String sourceName;
    private Double score;
}
