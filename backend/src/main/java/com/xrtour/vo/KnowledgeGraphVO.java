package com.xrtour.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeGraphVO {
    private List<Category> categories;
    private List<Node> nodes;
    private List<Link> links;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Category {
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Node {
        private String id;
        private Long rawId;
        private String name;
        private String itemType;
        private String categoryName;
        private Integer category;
        private String summary;
        private String tags;
        private Long resourceId;
        private Integer status;
        private Integer symbolSize;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Link {
        private String id;
        private Long rawId;
        private String source;
        private String target;
        private String relationType;
        private String relationLabel;
        private String description;
        private Integer status;
    }
}
