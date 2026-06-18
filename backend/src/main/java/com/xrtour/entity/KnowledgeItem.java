package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_knowledge_item")
public class KnowledgeItem extends BaseEntity {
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
