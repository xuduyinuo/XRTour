package com.xrtour;

import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.vo.DistanceTipVO;
import com.xrtour.vo.RecommendedRouteVO;
import com.xrtour.vo.RecommendedStopVO;
import com.xrtour.vo.RouteRecommendResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RouteRecommendationContractTest {
    @Test
    void recommendationModelsStoreStructuredResult() {
        RouteRecommendRequest request = new RouteRecommendRequest();
        request.setInterests(List.of("自然风光", "亲子乡村"));
        request.setDuration("1天");
        request.setCrowd("亲子家庭");
        request.setSeason("夏季");
        request.setTransport("自驾");

        RecommendedStopVO stop = new RecommendedStopVO();
        stop.setResourceId(3001L);
        stop.setName("仙人洞镇山水秘境");
        stop.setSummary("山水相依的生态旅游资源");
        stop.setCulturalTags("山水,生态,研学");
        stop.setSort(1);

        DistanceTipVO tip = new DistanceTipVO();
        tip.setFromResourceId(3001L);
        tip.setToResourceId(3003L);
        tip.setDistanceKm(2.4);
        tip.setLevel("较近");
        tip.setTip("较近，适合连续游览");

        RecommendedRouteVO route = new RecommendedRouteVO();
        route.setRouteId(4001L);
        route.setName("山水文化一日游");
        route.setMatchScore(86);
        route.setMatchReasons(List.of("命中兴趣：自然风光", "适合人群：亲子家庭"));
        route.setResourceStops(List.of(stop));
        route.setDistanceTips(List.of(tip));
        route.setRecommendationText("适合亲子家庭的一日山水文化路线。");
        route.setGenerated(false);

        RouteRecommendResponse response = new RouteRecommendResponse();
        response.setRequestSummary("自然风光、亲子乡村 / 1天 / 亲子家庭 / 夏季 / 自驾");
        response.setItems(List.of(route));
        response.setFallbackUsed(false);
        response.setAiEnhanced(false);

        assertThat(request.getInterests()).contains("自然风光");
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).getMatchScore()).isEqualTo(86);
        assertThat(response.getItems().get(0).getResourceStops().get(0).getName()).contains("山水");
        assertThat(response.getItems().get(0).getDistanceTips().get(0).getLevel()).isEqualTo("较近");
    }

    @Test
    void distanceCalculatorClassifiesNearMediumFarAndUnknown() {
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(2.9)).isEqualTo("较近");
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(3.0)).isEqualTo("较近");
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(6.0)).isEqualTo("适中");
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(10.0)).isEqualTo("适中");
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(12.0)).isEqualTo("较远");
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(null)).isEqualTo("未知");
    }

    @Test
    void distanceCalculatorBuildsReadableTip() {
        DistanceTipVO near = com.xrtour.recommendation.DistanceCalculator.between(
                3001L, "122.997000", "39.895000",
                3003L, "123.012000", "39.902000");

        assertThat(near.getFromResourceId()).isEqualTo(3001L);
        assertThat(near.getToResourceId()).isEqualTo(3003L);
        assertThat(near.getDistanceKm()).isGreaterThan(0);
        assertThat(near.getLevel()).isEqualTo("较近");
        assertThat(near.getTip()).contains("适合连续游览");

        DistanceTipVO unknown = com.xrtour.recommendation.DistanceCalculator.between(
                3001L, "", "39.895000",
                3003L, "123.012000", "bad");

        assertThat(unknown.getDistanceKm()).isNull();
        assertThat(unknown.getLevel()).isEqualTo("未知");
        assertThat(unknown.getTip()).contains("暂不可用");
    }

    @Test
    void distanceCalculatorRejectsParseableOutOfRangeCoordinates() {
        DistanceTipVO invalidLongitude = com.xrtour.recommendation.DistanceCalculator.between(
                3001L, "999", "39.895000",
                3003L, "123.012000", "39.902000");
        DistanceTipVO invalidLatitude = com.xrtour.recommendation.DistanceCalculator.between(
                3001L, "122.997000", "91",
                3003L, "123.012000", "39.902000");

        assertThat(com.xrtour.recommendation.DistanceCalculator.distanceKm(
                "999", "39.895000", "123.012000", "39.902000")).isNull();
        assertThat(com.xrtour.recommendation.DistanceCalculator.distanceKm(
                "122.997000", "91", "123.012000", "39.902000")).isNull();
        assertThat(invalidLongitude.getDistanceKm()).isNull();
        assertThat(invalidLongitude.getLevel()).isEqualTo("未知");
        assertThat(invalidLongitude.getTip()).contains("暂不可用");
        assertThat(invalidLatitude.getDistanceKm()).isNull();
        assertThat(invalidLatitude.getLevel()).isEqualTo("未知");
        assertThat(invalidLatitude.getTip()).contains("暂不可用");
    }

    @Test
    void distanceCalculatorHandlesAntipodalInputWithoutNan() {
        Double distance = com.xrtour.recommendation.DistanceCalculator.distanceKm(
                "0", "0", "180", "0");

        assertThat(distance).isNotNull();
        assertThat(distance).isGreaterThan(0);
        assertThat(distance).isNotNaN();
    }
}
