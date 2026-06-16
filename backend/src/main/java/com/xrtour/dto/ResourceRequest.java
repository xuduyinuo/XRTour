package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResourceRequest {
    @NotBlank
    private String name;
    @NotNull
    private Long categoryId;
    @NotBlank
    private String resourceType;
    @Size(max = 200, message = "简介不能超过200字")
    private String summary;
    @Size(max = 3000, message = "详情不能超过3000字")
    private String detail;
    private String coverImage;
    private String imageUrls;
    private String address;
    private String longitude;
    private String latitude;
    private String recommendSeason;
    private String suitableCrowd;
    private String culturalTags;
    private Integer sort;
    private Integer status;
}
