package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_knowledge_relation")
public class KnowledgeRelation extends BaseEntity {
    private Long sourceItemId;
    private Long targetItemId;
    private String relationType;
    private String relationLabel;
    private String description;
    private Integer sort;
    private Integer status;
}
