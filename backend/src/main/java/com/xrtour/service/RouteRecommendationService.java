package com.xrtour.service;

import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.vo.RouteRecommendResponse;

public interface RouteRecommendationService {
    RouteRecommendResponse recommend(RouteRecommendRequest request);
}
