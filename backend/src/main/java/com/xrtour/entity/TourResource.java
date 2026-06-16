package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_tour_resource")
public class TourResource extends BaseEntity {
    private String name;
    private Long categoryId;
    private String resourceType;
    private String summary;
    private String detail;
    private String coverImage;
    private String imageUrls;
    private String address;
    private String longitude;
    private String latitude;
    private String recommendSeason;
    private String suitableCrowd;
    private String culturalTags;
    private Long viewCount;
    private Integer sort;
    private Integer status;
}
