package com.xrtour.vo;

import lombok.Data;

@Data
public class RecommendedStopVO {
    private Long resourceId;
    private String name;
    private String summary;
    private String coverImage;
    private String address;
    private String culturalTags;
    private String longitude;
    private String latitude;
    private Integer sort;
}
