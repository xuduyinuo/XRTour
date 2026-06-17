package com.xrtour.vo;

import lombok.Data;

@Data
public class DistanceTipVO {
    private Long fromResourceId;
    private Long toResourceId;
    private Double distanceKm;
    private String level;
    private String tip;
}
