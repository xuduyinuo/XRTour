package com.xrtour.controller.publicapi;

import com.xrtour.common.Result;
import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.service.RouteRecommendationService;
import com.xrtour.vo.RouteRecommendResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/route-recommendations")
public class PublicRouteRecommendationController {
    private final RouteRecommendationService routeRecommendationService;

    public PublicRouteRecommendationController(RouteRecommendationService routeRecommendationService) {
        this.routeRecommendationService = routeRecommendationService;
    }

    @PostMapping
    public Result<RouteRecommendResponse> recommend(@Valid @RequestBody RouteRecommendRequest request) {
        return Result.ok(routeRecommendationService.recommend(request));
    }
}
