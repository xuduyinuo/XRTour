package com.xrtour.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KnowledgeRelationRequest {
    @NotNull(message = "源知识条目不能为空")
    private Long sourceItemId;
    @NotNull(message = "目标知识条目不能为空")
    private Long targetItemId;
    private String relationType;
    private String relationLabel;
    private String description;
    private Integer sort;
    private Integer status;
}
