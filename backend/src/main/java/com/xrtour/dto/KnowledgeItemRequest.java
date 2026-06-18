package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KnowledgeItemRequest {
    @NotBlank(message = "标题不能为空")
    private String title;
    private Long resourceId;
    private Long categoryId;
    private String itemType;
    private String summary;
    private String content;
    private String culturalMeaning;
    private String tourismValue;
    private String tags;
    private String sourceName;
    private String sourceUrl;
    private String sourceNote;
    private Integer sort;
    private Integer status;
}
