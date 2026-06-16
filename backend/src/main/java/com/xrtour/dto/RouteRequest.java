package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class RouteRequest {
    @NotBlank
    private String name;
    private String theme;
    @Size(max = 200, message = "简介不能超过200字")
    private String summary;
    @Size(max = 3000, message = "详情不能超过3000字")
    private String detail;
    private String coverImage;
    private String duration;
    private String suitableCrowd;
    private String recommendSeason;
    private Integer sort;
    private Integer status;
    private List<Long> resourceIds;
}
