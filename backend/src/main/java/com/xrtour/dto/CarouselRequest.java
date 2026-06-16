package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CarouselRequest {
    @NotBlank
    private String title;
    private String subtitle;
    @NotBlank
    private String imageUrl;
    private String linkType;
    private Long linkId;
    private String linkUrl;
    private Integer sort;
    private Integer status;
}
