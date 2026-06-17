package com.xrtour.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RouteRecommendResponse {
    private String requestSummary;
    private String message;
    private List<RecommendedRouteVO> items = new ArrayList<>();
    private boolean fallbackUsed;
    private boolean aiEnhanced;
}
