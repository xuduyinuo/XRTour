package com.xrtour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class RouteRecommendRequest {
    @NotEmpty(message = "请选择至少一个兴趣方向")
    private List<String> interests;

    @NotBlank(message = "请选择游览时长")
    private String duration;

    @NotBlank(message = "请选择同行人群")
    private String crowd;

    @NotBlank(message = "请选择出行季节")
    private String season;

    @NotBlank(message = "请选择交通方式")
    private String transport;
}
