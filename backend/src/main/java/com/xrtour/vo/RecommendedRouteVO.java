package com.xrtour.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RecommendedRouteVO {
    private Long routeId;
    private String name;
    private String theme;
    private String summary;
    private String duration;
    private String suitableCrowd;
    private String recommendSeason;
    private Integer matchScore;
    private List<String> matchReasons = new ArrayList<>();
    private List<RecommendedStopVO> resourceStops = new ArrayList<>();
    private List<DistanceTipVO> distanceTips = new ArrayList<>();
    private String recommendationText;
    private boolean generated;
}
