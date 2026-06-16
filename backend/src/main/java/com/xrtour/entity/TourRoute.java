package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_tour_route")
public class TourRoute extends BaseEntity {
    private String name;
    private String theme;
    private String summary;
    private String detail;
    private String coverImage;
    private String duration;
    private String suitableCrowd;
    private String recommendSeason;
    private Integer sort;
    private Integer status;
}
