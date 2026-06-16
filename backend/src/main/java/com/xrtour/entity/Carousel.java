package com.xrtour.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xrt_carousel")
public class Carousel extends BaseEntity {
    private String title;
    private String subtitle;
    private String imageUrl;
    private String linkType;
    private Long linkId;
    private String linkUrl;
    private Integer sort;
    private Integer status;
}
