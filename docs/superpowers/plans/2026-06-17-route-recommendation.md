# Route Recommendation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a public smart route recommendation feature that ranks existing routes, falls back to generated resource combinations, shows distance tips, and optionally uses AI to polish explanations.

**Architecture:** Add a focused backend recommendation module with request/response DTOs, pure scoring/distance helpers, a service that orchestrates route/resource reads, and a public controller. Add a Vue public page at `/recommend` plus API/types/navigation entries; AI polishing is optional and cannot change the deterministic recommendation result.

**Tech Stack:** Spring Boot 3, Java 17, MyBatis-Plus, Spring AI Alibaba DashScope, JUnit 5/AssertJ, Vue 3, TypeScript, Element Plus, Vite.

---

## File Structure

Backend files:

- Create `backend/src/main/java/com/xrtour/dto/RouteRecommendRequest.java`: validated public recommendation request.
- Create `backend/src/main/java/com/xrtour/vo/DistanceTipVO.java`: distance hint returned between stops.
- Create `backend/src/main/java/com/xrtour/vo/RecommendedStopVO.java`: route stop resource projection.
- Create `backend/src/main/java/com/xrtour/vo/RecommendedRouteVO.java`: single recommendation result.
- Create `backend/src/main/java/com/xrtour/vo/RouteRecommendResponse.java`: top-level response.
- Create `backend/src/main/java/com/xrtour/recommendation/DistanceCalculator.java`: Haversine distance and distance level logic.
- Create `backend/src/main/java/com/xrtour/recommendation/RouteRecommendationScorer.java`: deterministic route/resource scoring.
- Create `backend/src/main/java/com/xrtour/service/RouteRecommendationService.java`: service contract.
- Create `backend/src/main/java/com/xrtour/service/impl/RouteRecommendationServiceImpl.java`: orchestration, fallback generation, optional AI text polishing.
- Create `backend/src/main/java/com/xrtour/controller/publicapi/PublicRouteRecommendationController.java`: `POST /api/public/route-recommendations`.
- Test `backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java`: pure algorithm and service contract coverage.

Frontend files:

- Modify `frontend/src/types/index.ts`: add recommendation request/response types and widen `resourceType`.
- Modify `frontend/src/api/public.ts`: add `publicRouteRecommendations`.
- Create `frontend/src/views/public/RouteRecommendView.vue`: preference form and recommendation results.
- Modify `frontend/src/router/index.ts`: add `/recommend`.
- Modify `frontend/src/layout/PublicLayout.vue`: add "智能推荐" navigation entry.
- Modify `frontend/src/views/public/RouteListView.vue`: add "帮我推荐路线" entry button.
- Modify `frontend/src/styles/main.css`: add responsive styles for the recommendation page.

## Task 1: Backend Request And Response Models

**Files:**
- Create: `backend/src/main/java/com/xrtour/dto/RouteRecommendRequest.java`
- Create: `backend/src/main/java/com/xrtour/vo/DistanceTipVO.java`
- Create: `backend/src/main/java/com/xrtour/vo/RecommendedStopVO.java`
- Create: `backend/src/main/java/com/xrtour/vo/RecommendedRouteVO.java`
- Create: `backend/src/main/java/com/xrtour/vo/RouteRecommendResponse.java`
- Test: `backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java`

- [ ] **Step 1: Write the failing model test**

Add this test class:

```java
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
}
```

- [ ] **Step 2: Run the model test to verify it fails**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: FAIL with compilation errors for missing `RouteRecommendRequest`, `DistanceTipVO`, `RecommendedRouteVO`, `RecommendedStopVO`, and `RouteRecommendResponse`.

- [ ] **Step 3: Create `RouteRecommendRequest`**

```java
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
```

- [ ] **Step 4: Create VO classes**

`DistanceTipVO.java`:

```java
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
```

`RecommendedStopVO.java`:

```java
package com.xrtour.vo;

import lombok.Data;

@Data
public class RecommendedStopVO {
    private Long resourceId;
    private String name;
    private String summary;
    private String coverImage;
    private String address;
    private String culturalTags;
    private String longitude;
    private String latitude;
    private Integer sort;
}
```

`RecommendedRouteVO.java`:

```java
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
```

`RouteRecommendResponse.java`:

```java
package com.xrtour.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class RouteRecommendResponse {
    private String requestSummary;
    private List<RecommendedRouteVO> items = new ArrayList<>();
    private boolean fallbackUsed;
    private boolean aiEnhanced;
    private String message;
}
```

- [ ] **Step 5: Run the model test to verify it passes**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/com/xrtour/dto/RouteRecommendRequest.java backend/src/main/java/com/xrtour/vo/DistanceTipVO.java backend/src/main/java/com/xrtour/vo/RecommendedStopVO.java backend/src/main/java/com/xrtour/vo/RecommendedRouteVO.java backend/src/main/java/com/xrtour/vo/RouteRecommendResponse.java backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java
git commit -m "feat: add route recommendation contracts"
```

## Task 2: Distance Calculator

**Files:**
- Create: `backend/src/main/java/com/xrtour/recommendation/DistanceCalculator.java`
- Modify: `backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java`

- [ ] **Step 1: Add failing distance tests**

Append these tests to `RouteRecommendationContractTest`:

```java
    @Test
    void distanceCalculatorClassifiesNearMediumFarAndUnknown() {
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(2.9)).isEqualTo("较近");
        assertThat(com.xrtour.recommendation.DistanceCalculator.levelForKm(6.0)).isEqualTo("适中");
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
```

- [ ] **Step 2: Run the distance tests to verify they fail**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: FAIL with missing `DistanceCalculator`.

- [ ] **Step 3: Implement `DistanceCalculator`**

```java
package com.xrtour.recommendation;

import com.xrtour.vo.DistanceTipVO;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DistanceCalculator {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {
    }

    public static DistanceTipVO between(Long fromResourceId,
                                        String fromLongitude,
                                        String fromLatitude,
                                        Long toResourceId,
                                        String toLongitude,
                                        String toLatitude) {
        DistanceTipVO tip = new DistanceTipVO();
        tip.setFromResourceId(fromResourceId);
        tip.setToResourceId(toResourceId);
        Double distance = distanceKm(fromLongitude, fromLatitude, toLongitude, toLatitude);
        tip.setDistanceKm(distance);
        tip.setLevel(levelForKm(distance));
        tip.setTip(textForLevel(tip.getLevel()));
        return tip;
    }

    public static Double distanceKm(String fromLongitude, String fromLatitude, String toLongitude, String toLatitude) {
        try {
            if (!StringUtils.hasText(fromLongitude) || !StringUtils.hasText(fromLatitude)
                    || !StringUtils.hasText(toLongitude) || !StringUtils.hasText(toLatitude)) {
                return null;
            }
            double lon1 = Math.toRadians(Double.parseDouble(fromLongitude));
            double lat1 = Math.toRadians(Double.parseDouble(fromLatitude));
            double lon2 = Math.toRadians(Double.parseDouble(toLongitude));
            double lat2 = Math.toRadians(Double.parseDouble(toLatitude));
            double latDelta = lat2 - lat1;
            double lonDelta = lon2 - lon1;
            double a = Math.pow(Math.sin(latDelta / 2), 2)
                    + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(lonDelta / 2), 2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
            return BigDecimal.valueOf(EARTH_RADIUS_KM * c).setScale(1, RoundingMode.HALF_UP).doubleValue();
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static String levelForKm(Double distanceKm) {
        if (distanceKm == null) {
            return "未知";
        }
        if (distanceKm <= 3) {
            return "较近";
        }
        if (distanceKm <= 10) {
            return "适中";
        }
        return "较远";
    }

    public static String textForLevel(String level) {
        return switch (level) {
            case "较近" -> "较近，适合连续游览";
            case "适中" -> "适中，建议预留交通时间";
            case "较远" -> "较远，建议自驾或团队交通";
            default -> "距离信息暂不可用";
        };
    }
}
```

- [ ] **Step 4: Run the distance tests**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/xrtour/recommendation/DistanceCalculator.java backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java
git commit -m "feat: add route distance tips"
```

## Task 3: Deterministic Scoring

**Files:**
- Create: `backend/src/main/java/com/xrtour/recommendation/RouteRecommendationScorer.java`
- Modify: `backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java`

- [ ] **Step 1: Add failing scorer tests**

Append these tests and helper methods to `RouteRecommendationContractTest`:

```java
    @Test
    void scorerRanksRouteByInterestDurationCrowdSeasonAndTransport() {
        RouteRecommendRequest request = recommendationRequest(
                List.of("自然风光", "亲子乡村"), "1天", "亲子家庭", "夏季", "自驾");
        com.xrtour.entity.TourRoute route = route(
                4001L, "山水文化一日游", "生态研学",
                "串联自然景观与民族文化内容的一日游线路。",
                "上午游览山水秘境，下午参观文化展示点。",
                "1天", "家庭游客、研学团队、亲子家庭", "春季、夏季、秋季");
        List<com.xrtour.entity.TourResource> resources = List.of(
                resource(3001L, "仙人洞镇山水秘境", "SCENIC_SPOT", "山水,生态,研学", "家庭游客、研学团队", "春季、夏季、秋季", "122.997000", "39.895000"),
                resource(3003L, "天门山森林步道", "SCENIC_SPOT", "森林,徒步,自然教育", "徒步爱好者、亲子家庭", "5月-10月", "123.012000", "39.902000"));

        com.xrtour.recommendation.RouteRecommendationScorer.ScoreResult score =
                com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(request, route, resources);

        assertThat(score.score()).isGreaterThanOrEqualTo(70);
        assertThat(score.reasons()).anyMatch(reason -> reason.contains("命中兴趣"));
        assertThat(score.reasons()).anyMatch(reason -> reason.contains("游览时长"));
        assertThat(score.reasons()).anyMatch(reason -> reason.contains("适合人群"));
        assertThat(score.reasons()).anyMatch(reason -> reason.contains("季节匹配"));
    }

    @Test
    void scorerScoresGeneratedResourceCandidates() {
        RouteRecommendRequest request = recommendationRequest(
                List.of("满族文化", "非遗体验"), "半天", "亲子家庭", "全年", "步行慢游");
        com.xrtour.entity.TourResource heritage = resource(3006L, "仙人洞满族剪纸工坊", "HERITAGE_EXPERIENCE", "非遗,剪纸,满族文化", "亲子家庭、学生团队", "全年", "122.982000", "39.884000");
        com.xrtour.entity.TourResource coastal = resource(3009L, "黑岛海岸日出点", "SCENIC_SPOT", "海岸,日出,摄影", "摄影游客、自驾游客", "夏季、秋季", "123.394000", "39.548000");

        assertThat(com.xrtour.recommendation.RouteRecommendationScorer.scoreResource(request, heritage))
                .isGreaterThan(com.xrtour.recommendation.RouteRecommendationScorer.scoreResource(request, coastal));
    }

    private RouteRecommendRequest recommendationRequest(List<String> interests, String duration, String crowd, String season, String transport) {
        RouteRecommendRequest request = new RouteRecommendRequest();
        request.setInterests(interests);
        request.setDuration(duration);
        request.setCrowd(crowd);
        request.setSeason(season);
        request.setTransport(transport);
        return request;
    }

    private com.xrtour.entity.TourRoute route(Long id, String name, String theme, String summary, String detail, String duration, String crowd, String season) {
        com.xrtour.entity.TourRoute route = new com.xrtour.entity.TourRoute();
        route.setId(id);
        route.setName(name);
        route.setTheme(theme);
        route.setSummary(summary);
        route.setDetail(detail);
        route.setDuration(duration);
        route.setSuitableCrowd(crowd);
        route.setRecommendSeason(season);
        route.setStatus(1);
        return route;
    }

    private com.xrtour.entity.TourResource resource(Long id, String name, String type, String tags, String crowd, String season, String longitude, String latitude) {
        com.xrtour.entity.TourResource resource = new com.xrtour.entity.TourResource();
        resource.setId(id);
        resource.setName(name);
        resource.setResourceType(type);
        resource.setSummary(name + "适合文旅体验");
        resource.setDetail(name + "包含地方文化和游览内容");
        resource.setCulturalTags(tags);
        resource.setSuitableCrowd(crowd);
        resource.setRecommendSeason(season);
        resource.setLongitude(longitude);
        resource.setLatitude(latitude);
        resource.setStatus(1);
        return resource;
    }
```

- [ ] **Step 2: Run scorer tests to verify they fail**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: FAIL with missing `RouteRecommendationScorer`.

- [ ] **Step 3: Implement `RouteRecommendationScorer`**

```java
package com.xrtour.recommendation;

import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RouteRecommendationScorer {
    private RouteRecommendationScorer() {
    }

    public record ScoreResult(int score, List<String> reasons) {
    }

    public static ScoreResult scoreRoute(RouteRecommendRequest request, TourRoute route, List<TourResource> resources) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        String routeText = join(route.getName(), route.getTheme(), route.getSummary(), route.getDetail());
        String resourceText = resources.stream()
                .map(resource -> join(resource.getName(), resource.getResourceType(), resource.getSummary(), resource.getDetail(), resource.getCulturalTags()))
                .reduce("", (left, right) -> left + " " + right);

        List<String> matchedInterests = request.getInterests().stream()
                .filter(interest -> containsAny(routeText + " " + resourceText, interest, interestAliases(interest)))
                .toList();
        if (!matchedInterests.isEmpty()) {
            score += Math.min(45, matchedInterests.size() * 18);
            reasons.add("命中兴趣：" + String.join("、", matchedInterests));
        }

        if (containsAny(route.getDuration(), request.getDuration())) {
            score += 20;
            reasons.add("游览时长匹配：" + request.getDuration());
        }

        String crowdText = join(route.getSuitableCrowd(), resources.stream().map(TourResource::getSuitableCrowd).reduce("", (left, right) -> left + " " + right));
        if (containsAny(crowdText, request.getCrowd(), crowdAliases(request.getCrowd()))) {
            score += 15;
            reasons.add("适合人群：" + request.getCrowd());
        }

        String seasonText = join(route.getRecommendSeason(), resources.stream().map(TourResource::getRecommendSeason).reduce("", (left, right) -> left + " " + right));
        if (containsAny(seasonText, request.getSeason()) || containsAny(seasonText, "全年")) {
            score += containsAny(seasonText, request.getSeason()) ? 10 : 6;
            reasons.add("季节匹配：" + request.getSeason());
        }

        int transportScore = transportScore(request.getTransport(), resources);
        score += transportScore;
        if (transportScore > 0) {
            reasons.add("交通方式提示：" + transportReason(request.getTransport(), transportScore));
        }

        return new ScoreResult(Math.min(100, score), reasons);
    }

    public static int scoreResource(RouteRecommendRequest request, TourResource resource) {
        int score = 0;
        String text = join(resource.getName(), resource.getResourceType(), resource.getSummary(), resource.getDetail(), resource.getCulturalTags());
        for (String interest : request.getInterests()) {
            if (containsAny(text, interest, interestAliases(interest))) {
                score += 20;
            }
        }
        if (containsAny(resource.getSuitableCrowd(), request.getCrowd(), crowdAliases(request.getCrowd()))) {
            score += 12;
        }
        if (containsAny(resource.getRecommendSeason(), request.getSeason()) || containsAny(resource.getRecommendSeason(), "全年")) {
            score += 8;
        }
        return score;
    }

    private static int transportScore(String transport, List<TourResource> resources) {
        if (!StringUtils.hasText(transport)) {
            return 0;
        }
        if (transport.contains("自驾") || transport.contains("团队大巴")) {
            return 10;
        }
        if (transport.contains("步行")) {
            return maxNeighborDistance(resources) <= 3 ? 10 : 4;
        }
        if (transport.contains("公交") || transport.contains("客运")) {
            double distance = maxNeighborDistance(resources);
            return distance <= 10 ? 8 : 3;
        }
        return 5;
    }

    private static String transportReason(String transport, int score) {
        if (transport.contains("自驾") || transport.contains("团队大巴")) {
            return "该交通方式适合串联多个点位";
        }
        if (transport.contains("步行")) {
            return score >= 8 ? "点位较近，适合慢游" : "部分点位较分散，建议减少停留点";
        }
        if (transport.contains("公交") || transport.contains("客运")) {
            return score >= 8 ? "点位距离适中，建议预留换乘时间" : "点位较远，建议确认交通安排";
        }
        return "可按实际交通条件调整";
    }

    private static double maxNeighborDistance(List<TourResource> resources) {
        double max = 0;
        for (int i = 0; i < resources.size() - 1; i++) {
            TourResource current = resources.get(i);
            TourResource next = resources.get(i + 1);
            Double distance = DistanceCalculator.distanceKm(current.getLongitude(), current.getLatitude(), next.getLongitude(), next.getLatitude());
            if (distance != null) {
                max = Math.max(max, distance);
            }
        }
        return max;
    }

    private static boolean containsAny(String text, String value, List<String> aliases) {
        if (containsAny(text, value)) {
            return true;
        }
        return aliases.stream().anyMatch(alias -> containsAny(text, alias));
    }

    private static boolean containsAny(String text, String value) {
        if (!StringUtils.hasText(text) || !StringUtils.hasText(value)) {
            return false;
        }
        return normalize(text).contains(normalize(value));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replace(" ", "");
    }

    private static String join(String... values) {
        return String.join(" ", java.util.Arrays.stream(values).filter(StringUtils::hasText).toList());
    }

    private static List<String> interestAliases(String interest) {
        if (!StringUtils.hasText(interest)) {
            return List.of();
        }
        if (interest.contains("自然")) {
            return List.of("山水", "森林", "溪谷", "湿地", "生态", "SCENIC_SPOT");
        }
        if (interest.contains("满族")) {
            return List.of("满族", "婚俗", "剪纸", "民俗");
        }
        if (interest.contains("民族团结")) {
            return List.of("民族团结", "交流交往交融", "共建");
        }
        if (interest.contains("亲子") || interest.contains("乡村")) {
            return List.of("亲子", "家庭", "乡村", "农事", "民宿", "RURAL_SERVICE");
        }
        if (interest.contains("非遗")) {
            return List.of("非遗", "剪纸", "手作", "HERITAGE_EXPERIENCE");
        }
        if (interest.contains("研学")) {
            return List.of("研学", "学生", "课堂", "STUDY_BASE");
        }
        return List.of();
    }

    private static List<String> crowdAliases(String crowd) {
        if (!StringUtils.hasText(crowd)) {
            return List.of();
        }
        if (crowd.contains("亲子")) {
            return List.of("家庭游客", "家庭", "亲子");
        }
        if (crowd.contains("学生")) {
            return List.of("学生", "研学", "中小学生");
        }
        if (crowd.contains("自驾")) {
            return List.of("自驾", "摄影游客");
        }
        if (crowd.contains("文化")) {
            return List.of("文化游客", "学生团队");
        }
        return List.of();
    }
}
```

- [ ] **Step 4: Run scorer tests**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/xrtour/recommendation/RouteRecommendationScorer.java backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java
git commit -m "feat: add route recommendation scoring"
```

## Task 4: Backend Recommendation Service

**Files:**
- Create: `backend/src/main/java/com/xrtour/service/RouteRecommendationService.java`
- Create: `backend/src/main/java/com/xrtour/service/impl/RouteRecommendationServiceImpl.java`
- Modify: `backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java`

- [ ] **Step 1: Add service behavior tests**

Append this lightweight service test to `RouteRecommendationContractTest`. It uses in-memory subclassing so it does not need a database:

```java
    @Test
    void serviceBuildsGeneratedFallbackWhenRoutesScoreLow() {
        RouteRecommendRequest request = recommendationRequest(
                List.of("非遗体验", "满族文化"), "半天", "亲子家庭", "全年", "步行慢游");
        TestableRouteRecommendationService service = new TestableRouteRecommendationService(
                List.of(),
                List.of(
                        resource(3006L, "仙人洞满族剪纸工坊", "HERITAGE_EXPERIENCE", "非遗,剪纸,满族文化", "亲子家庭、学生团队", "全年", "122.982000", "39.884000"),
                        resource(3011L, "满族婚俗展示馆", "HERITAGE_EXPERIENCE", "满族婚俗,民俗,展示馆", "文化游客、研学团队、亲子家庭", "全年", "122.978000", "39.889000"),
                        resource(3013L, "仙人洞民俗节庆广场", "CULTURAL_STORY", "民俗节庆,集市,公共文化", "文化游客、社区游客", "全年", "122.985000", "39.886000")
                ));

        RouteRecommendResponse response = service.recommend(request);

        assertThat(response.isFallbackUsed()).isTrue();
        assertThat(response.getItems()).hasSize(1);
        assertThat(response.getItems().get(0).isGenerated()).isTrue();
        assertThat(response.getItems().get(0).getResourceStops()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(response.getItems().get(0).getRecommendationText()).contains("非遗体验");
    }

    static class TestableRouteRecommendationService extends com.xrtour.service.impl.RouteRecommendationServiceImpl {
        private final List<com.xrtour.entity.TourRoute> routes;
        private final List<com.xrtour.entity.TourResource> resources;

        TestableRouteRecommendationService(List<com.xrtour.entity.TourRoute> routes, List<com.xrtour.entity.TourResource> resources) {
            super(null, null, null, null, null, "");
            this.routes = routes;
            this.resources = resources;
        }

        @Override
        protected List<com.xrtour.entity.TourRoute> enabledRoutes() {
            return routes;
        }

        @Override
        protected List<com.xrtour.entity.TourResource> enabledResources() {
            return resources;
        }

        @Override
        protected List<com.xrtour.entity.TourResource> resourcesForRoute(Long routeId) {
            return List.of();
        }
    }
```

- [ ] **Step 2: Run service test to verify it fails**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: FAIL with missing `RouteRecommendationServiceImpl`.

- [ ] **Step 3: Create service interface**

```java
package com.xrtour.service;

import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.vo.RouteRecommendResponse;

public interface RouteRecommendationService {
    RouteRecommendResponse recommend(RouteRecommendRequest request);
}
```

- [ ] **Step 4: Implement service orchestration**

```java
package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.entity.RouteResource;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;
import com.xrtour.mapper.RouteResourceMapper;
import com.xrtour.mapper.TourResourceMapper;
import com.xrtour.mapper.TourRouteMapper;
import com.xrtour.recommendation.DistanceCalculator;
import com.xrtour.recommendation.RouteRecommendationScorer;
import com.xrtour.service.RouteRecommendationService;
import com.xrtour.vo.DistanceTipVO;
import com.xrtour.vo.RecommendedRouteVO;
import com.xrtour.vo.RecommendedStopVO;
import com.xrtour.vo.RouteRecommendResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RouteRecommendationServiceImpl implements RouteRecommendationService {
    private static final int FALLBACK_THRESHOLD = 60;

    private final TourRouteMapper tourRouteMapper;
    private final TourResourceMapper tourResourceMapper;
    private final RouteResourceMapper routeResourceMapper;
    private final ObjectProvider<ChatModel> chatModelProvider;
    private final String apiKey;

    public RouteRecommendationServiceImpl(TourRouteMapper tourRouteMapper,
                                          TourResourceMapper tourResourceMapper,
                                          RouteResourceMapper routeResourceMapper,
                                          ObjectProvider<ChatModel> chatModelProvider,
                                          @Value("${spring.ai.dashscope.api-key:}") String apiKey) {
        this(tourRouteMapper, tourResourceMapper, routeResourceMapper, chatModelProvider, null, apiKey);
    }

    protected RouteRecommendationServiceImpl(TourRouteMapper tourRouteMapper,
                                             TourResourceMapper tourResourceMapper,
                                             RouteResourceMapper routeResourceMapper,
                                             ObjectProvider<ChatModel> chatModelProvider,
                                             ChatModel ignored,
                                             String apiKey) {
        this.tourRouteMapper = tourRouteMapper;
        this.tourResourceMapper = tourResourceMapper;
        this.routeResourceMapper = routeResourceMapper;
        this.chatModelProvider = chatModelProvider;
        this.apiKey = apiKey;
    }

    @Override
    public RouteRecommendResponse recommend(RouteRecommendRequest request) {
        RouteRecommendResponse response = new RouteRecommendResponse();
        response.setRequestSummary(summary(request));

        List<RecommendedRouteVO> ranked = enabledRoutes().stream()
                .map(route -> buildExistingRecommendation(request, route, resourcesForRoute(route.getId())))
                .sorted(Comparator.comparing(RecommendedRouteVO::getMatchScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(3)
                .toList();

        if (!ranked.isEmpty()) {
            response.setItems(new ArrayList<>(ranked));
        }

        boolean needsFallback = ranked.isEmpty() || ranked.get(0).getMatchScore() < FALLBACK_THRESHOLD;
        if (needsFallback) {
            RecommendedRouteVO generated = buildGeneratedRecommendation(request);
            if (generated != null) {
                response.getItems().add(0, generated);
                response.setFallbackUsed(true);
            }
        }

        if (response.getItems().isEmpty()) {
            response.setMessage("暂未找到匹配路线，请放宽兴趣或出行条件后重试。");
            return response;
        }

        boolean aiEnhanced = polishWithAiIfAvailable(request, response.getItems());
        response.setAiEnhanced(aiEnhanced);
        return response;
    }

    protected List<TourRoute> enabledRoutes() {
        return tourRouteMapper.selectList(Wrappers.<TourRoute>lambdaQuery()
                .eq(TourRoute::getStatus, 1)
                .orderByDesc(TourRoute::getSort)
                .orderByDesc(TourRoute::getCreateTime));
    }

    protected List<TourResource> enabledResources() {
        return tourResourceMapper.selectList(Wrappers.<TourResource>lambdaQuery()
                .eq(TourResource::getStatus, 1)
                .orderByDesc(TourResource::getSort)
                .orderByDesc(TourResource::getCreateTime));
    }

    protected List<TourResource> resourcesForRoute(Long routeId) {
        List<Long> resourceIds = routeResourceMapper.selectList(Wrappers.<RouteResource>lambdaQuery()
                        .eq(RouteResource::getRouteId, routeId)
                        .orderByAsc(RouteResource::getSort))
                .stream()
                .map(RouteResource::getResourceId)
                .toList();
        if (resourceIds.isEmpty()) {
            return List.of();
        }
        Map<Long, TourResource> byId = tourResourceMapper.selectBatchIds(resourceIds).stream()
                .collect(Collectors.toMap(TourResource::getId, Function.identity()));
        return resourceIds.stream().map(byId::get).filter(java.util.Objects::nonNull).toList();
    }

    private RecommendedRouteVO buildExistingRecommendation(RouteRecommendRequest request, TourRoute route, List<TourResource> resources) {
        RouteRecommendationScorer.ScoreResult score = RouteRecommendationScorer.scoreRoute(request, route, resources);
        RecommendedRouteVO vo = new RecommendedRouteVO();
        vo.setRouteId(route.getId());
        vo.setName(route.getName());
        vo.setTheme(route.getTheme());
        vo.setSummary(route.getSummary());
        vo.setDuration(route.getDuration());
        vo.setSuitableCrowd(route.getSuitableCrowd());
        vo.setRecommendSeason(route.getRecommendSeason());
        vo.setMatchScore(score.score());
        vo.setMatchReasons(score.reasons());
        vo.setGenerated(false);
        vo.setResourceStops(toStops(resources));
        vo.setDistanceTips(toDistanceTips(resources));
        vo.setRecommendationText(ruleText(request, vo));
        return vo;
    }

    private RecommendedRouteVO buildGeneratedRecommendation(RouteRecommendRequest request) {
        List<TourResource> selected = enabledResources().stream()
                .sorted(Comparator.comparing((TourResource resource) -> RouteRecommendationScorer.scoreResource(request, resource)).reversed())
                .filter(resource -> RouteRecommendationScorer.scoreResource(request, resource) > 0)
                .limit(stopLimit(request.getDuration()))
                .toList();
        if (selected.size() < 2) {
            return null;
        }
        List<TourResource> ordered = orderByNearestNeighbor(selected);
        RecommendedRouteVO vo = new RecommendedRouteVO();
        vo.setName("为你定制的仙人洞镇" + request.getInterests().get(0) + "路线");
        vo.setTheme(String.join("、", request.getInterests()));
        vo.setSummary("根据你的兴趣、时长、人群、季节和交通方式生成的临时推荐路线。");
        vo.setDuration(request.getDuration());
        vo.setSuitableCrowd(request.getCrowd());
        vo.setRecommendSeason(request.getSeason());
        vo.setMatchScore(Math.min(88, 55 + ordered.size() * 8));
        vo.setMatchReasons(List.of("按兴趣组合资源：" + String.join("、", request.getInterests()), "适合人群：" + request.getCrowd(), "交通方式：" + request.getTransport()));
        vo.setGenerated(true);
        vo.setResourceStops(toStops(ordered));
        vo.setDistanceTips(toDistanceTips(ordered));
        vo.setRecommendationText(ruleText(request, vo));
        return vo;
    }

    private List<TourResource> orderByNearestNeighbor(List<TourResource> resources) {
        List<TourResource> remaining = new ArrayList<>(resources);
        List<TourResource> ordered = new ArrayList<>();
        ordered.add(remaining.remove(0));
        while (!remaining.isEmpty()) {
            TourResource current = ordered.get(ordered.size() - 1);
            TourResource nearest = remaining.stream()
                    .min(Comparator.comparing(resource -> {
                        Double distance = DistanceCalculator.distanceKm(current.getLongitude(), current.getLatitude(), resource.getLongitude(), resource.getLatitude());
                        return distance == null ? Double.MAX_VALUE : distance;
                    }))
                    .orElse(remaining.get(0));
            ordered.add(nearest);
            remaining.remove(nearest);
        }
        return ordered;
    }

    private List<RecommendedStopVO> toStops(List<TourResource> resources) {
        List<RecommendedStopVO> stops = new ArrayList<>();
        for (int i = 0; i < resources.size(); i++) {
            TourResource resource = resources.get(i);
            RecommendedStopVO stop = new RecommendedStopVO();
            stop.setResourceId(resource.getId());
            stop.setName(resource.getName());
            stop.setSummary(resource.getSummary());
            stop.setCoverImage(resource.getCoverImage());
            stop.setAddress(resource.getAddress());
            stop.setCulturalTags(resource.getCulturalTags());
            stop.setLongitude(resource.getLongitude());
            stop.setLatitude(resource.getLatitude());
            stop.setSort(i + 1);
            stops.add(stop);
        }
        return stops;
    }

    private List<DistanceTipVO> toDistanceTips(List<TourResource> resources) {
        List<DistanceTipVO> tips = new ArrayList<>();
        for (int i = 0; i < resources.size() - 1; i++) {
            TourResource current = resources.get(i);
            TourResource next = resources.get(i + 1);
            tips.add(DistanceCalculator.between(current.getId(), current.getLongitude(), current.getLatitude(), next.getId(), next.getLongitude(), next.getLatitude()));
        }
        return tips;
    }

    private int stopLimit(String duration) {
        if (duration != null && duration.contains("半天")) {
            return 3;
        }
        if (duration != null && duration.contains("2")) {
            return 5;
        }
        return 4;
    }

    private String ruleText(RouteRecommendRequest request, RecommendedRouteVO route) {
        String firstStop = route.getResourceStops().isEmpty() ? "核心资源" : route.getResourceStops().get(0).getName();
        return route.getName() + "适合" + request.getCrowd() + "，可围绕" + firstStop + "展开游览，主题聚焦"
                + String.join("、", request.getInterests()) + "。";
    }

    private boolean polishWithAiIfAvailable(RouteRecommendRequest request, List<RecommendedRouteVO> routes) {
        ChatModel chatModel = chatModelProvider == null ? null : chatModelProvider.getIfAvailable();
        if (!StringUtils.hasText(apiKey) || chatModel == null) {
            return false;
        }
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        boolean changed = false;
        for (RecommendedRouteVO route : routes) {
            try {
                String text = chatClient.prompt()
                        .system("你是仙人洞镇文旅路线推荐助手。只能基于输入信息说明适合谁、看什么、怎么组合、文化主题是什么。不要编造票价、营业时间、交通班次或实时路况。")
                        .user(aiPrompt(request, route))
                        .call()
                        .content();
                if (StringUtils.hasText(text)) {
                    route.setRecommendationText(text.trim());
                    changed = true;
                }
            } catch (Exception ignored) {
                return changed;
            }
        }
        return changed;
    }

    private String aiPrompt(RouteRecommendRequest request, RecommendedRouteVO route) {
        String stops = route.getResourceStops().stream()
                .map(stop -> stop.getSort() + ". " + stop.getName() + "：" + nullSafe(stop.getSummary()) + "，标签：" + nullSafe(stop.getCulturalTags()))
                .collect(Collectors.joining("\n"));
        return "游客偏好：" + summary(request) + "\n"
                + "路线：" + route.getName() + "\n"
                + "推荐原因：" + String.join("；", route.getMatchReasons()) + "\n"
                + "节点：\n" + stops + "\n"
                + "请用 120 字以内中文说明推荐理由。";
    }

    private String summary(RouteRecommendRequest request) {
        return String.join("、", request.getInterests()) + " / " + request.getDuration() + " / "
                + request.getCrowd() + " / " + request.getSeason() + " / " + request.getTransport();
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
```

- [ ] **Step 5: Run service tests**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add backend/src/main/java/com/xrtour/service/RouteRecommendationService.java backend/src/main/java/com/xrtour/service/impl/RouteRecommendationServiceImpl.java backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java
git commit -m "feat: build route recommendation service"
```

## Task 5: Public Recommendation API

**Files:**
- Create: `backend/src/main/java/com/xrtour/controller/publicapi/PublicRouteRecommendationController.java`
- Modify: `backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java`

- [ ] **Step 1: Add controller contract test**

Append this simple controller test to `RouteRecommendationContractTest`:

```java
    @Test
    void controllerReturnsServiceRecommendation() {
        RouteRecommendRequest request = recommendationRequest(List.of("自然风光"), "1天", "亲子家庭", "夏季", "自驾");
        RouteRecommendResponse expected = new RouteRecommendResponse();
        expected.setRequestSummary("自然风光 / 1天 / 亲子家庭 / 夏季 / 自驾");
        expected.setItems(List.of(new RecommendedRouteVO()));

        com.xrtour.controller.publicapi.PublicRouteRecommendationController controller =
                new com.xrtour.controller.publicapi.PublicRouteRecommendationController(value -> expected);

        com.xrtour.common.Result<RouteRecommendResponse> result = controller.recommend(request);

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData().getRequestSummary()).contains("自然风光");
    }
```

- [ ] **Step 2: Run controller test to verify it fails**

Run:

```bash
cd backend
mvn -Dtest=RouteRecommendationContractTest test
```

Expected: FAIL with missing `PublicRouteRecommendationController`.

- [ ] **Step 3: Implement public controller**

```java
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
```

- [ ] **Step 4: Run backend tests**

Run:

```bash
cd backend
mvn test
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add backend/src/main/java/com/xrtour/controller/publicapi/PublicRouteRecommendationController.java backend/src/test/java/com/xrtour/RouteRecommendationContractTest.java
git commit -m "feat: expose public route recommendations"
```

## Task 6: Frontend Types And API

**Files:**
- Modify: `frontend/src/types/index.ts`
- Modify: `frontend/src/api/public.ts`

- [ ] **Step 1: Add recommendation types**

In `frontend/src/types/index.ts`, widen `TourResource.resourceType` because seed data already includes `STUDY_BASE`, `HERITAGE_EXPERIENCE`, and `RURAL_SERVICE`, then append recommendation interfaces:

```ts
export interface TourResource {
  id: number
  name: string
  categoryId: number
  resourceType: 'SCENIC_SPOT' | 'CULTURAL_STORY' | 'STUDY_BASE' | 'HERITAGE_EXPERIENCE' | 'RURAL_SERVICE'
  summary?: string
  detail?: string
  coverImage?: string
  imageUrls?: string
  address?: string
  longitude?: string
  latitude?: string
  recommendSeason?: string
  suitableCrowd?: string
  culturalTags?: string
  viewCount: number
  sort: number
  status: number
}

export interface RouteRecommendRequest {
  interests: string[]
  duration: string
  crowd: string
  season: string
  transport: string
}

export interface DistanceTip {
  fromResourceId: number
  toResourceId: number
  distanceKm?: number
  level: string
  tip: string
}

export interface RecommendedStop {
  resourceId: number
  name: string
  summary?: string
  coverImage?: string
  address?: string
  culturalTags?: string
  longitude?: string
  latitude?: string
  sort: number
}

export interface RecommendedRoute {
  routeId?: number
  name: string
  theme?: string
  summary?: string
  duration?: string
  suitableCrowd?: string
  recommendSeason?: string
  matchScore: number
  matchReasons: string[]
  resourceStops: RecommendedStop[]
  distanceTips: DistanceTip[]
  recommendationText: string
  generated: boolean
}

export interface RouteRecommendResponse {
  requestSummary: string
  items: RecommendedRoute[]
  fallbackUsed: boolean
  aiEnhanced: boolean
  message?: string
}
```

- [ ] **Step 2: Add public API function**

Update import in `frontend/src/api/public.ts` to include the new types:

```ts
import type { AiChatLog, Carousel, Category, KnowledgeItem, KnowledgeRelation, Notice, PageResult, RouteRecommendRequest, RouteRecommendResponse, TourResource, TourRoute } from '@/types'
```

Append:

```ts
export function publicRouteRecommendations(data: RouteRecommendRequest) {
  return request.post<RouteRecommendResponse>('/public/route-recommendations', data)
}
```

- [ ] **Step 3: Run type check**

Run:

```bash
cd frontend
npm run build
```

Expected: PASS or fail only on pre-existing unrelated type errors. If it fails because the added interfaces conflict with existing names, fix the conflicting names in this task before committing.

- [ ] **Step 4: Commit**

```bash
git add frontend/src/types/index.ts frontend/src/api/public.ts
git commit -m "feat: add route recommendation frontend api"
```

## Task 7: Frontend Recommendation Page

**Files:**
- Create: `frontend/src/views/public/RouteRecommendView.vue`
- Modify: `frontend/src/router/index.ts`

- [ ] **Step 1: Create `RouteRecommendView.vue`**

```vue
<template>
  <section class="recommend-page">
    <div class="recommend-header">
      <div>
        <p class="eyebrow">AI 路线推荐</p>
        <h1>帮我规划仙人洞镇行程</h1>
      </div>
      <el-tag v-if="result?.aiEnhanced" type="success">AI 已增强说明</el-tag>
      <el-tag v-else-if="result" type="info">规则推荐结果</el-tag>
    </div>

    <div class="recommend-layout">
      <form class="recommend-panel" @submit.prevent="submit">
        <label>兴趣方向</label>
        <el-checkbox-group v-model="form.interests" class="choice-grid">
          <el-checkbox-button v-for="item in interestOptions" :key="item" :label="item" />
        </el-checkbox-group>

        <label>游览时长</label>
        <el-radio-group v-model="form.duration">
          <el-radio-button v-for="item in durationOptions" :key="item" :label="item" />
        </el-radio-group>

        <label>同行人群</label>
        <el-select v-model="form.crowd" placeholder="选择同行人群">
          <el-option v-for="item in crowdOptions" :key="item" :label="item" :value="item" />
        </el-select>

        <label>出行季节</label>
        <el-select v-model="form.season" placeholder="选择季节">
          <el-option v-for="item in seasonOptions" :key="item" :label="item" :value="item" />
        </el-select>

        <label>交通方式</label>
        <el-radio-group v-model="form.transport">
          <el-radio-button v-for="item in transportOptions" :key="item" :label="item" />
        </el-radio-group>

        <el-button type="primary" native-type="submit" :loading="loading">生成推荐</el-button>
      </form>

      <div class="recommend-results">
        <el-empty v-if="!result && !loading" description="选择偏好后生成路线推荐" />
        <el-skeleton v-if="loading" :rows="8" animated />
        <el-alert v-if="result?.message" type="warning" :closable="false" :title="result.message" />

        <article v-for="item in result?.items || []" :key="item.routeId || item.name" class="recommend-card">
          <div class="recommend-card-head">
            <div>
              <el-tag size="small" :type="item.generated ? 'warning' : 'success'">{{ item.generated ? '定制推荐' : '已有路线' }}</el-tag>
              <h2>{{ item.name }}</h2>
              <p>{{ item.recommendationText }}</p>
            </div>
            <div class="score">{{ item.matchScore }}</div>
          </div>

          <div class="reason-list">
            <el-tag v-for="reason in item.matchReasons" :key="reason" effect="plain">{{ reason }}</el-tag>
          </div>

          <div class="stop-list">
            <div v-for="stop in item.resourceStops" :key="stop.resourceId" class="stop-item">
              <span>{{ stop.sort }}</span>
              <div>
                <router-link :to="`/resources/${stop.resourceId}`">{{ stop.name }}</router-link>
                <p>{{ stop.summary }}</p>
                <small>{{ stop.culturalTags }}</small>
              </div>
            </div>
          </div>

          <div v-if="item.distanceTips.length" class="distance-list">
            <div v-for="tip in item.distanceTips" :key="`${tip.fromResourceId}-${tip.toResourceId}`">
              <strong>{{ tip.level }}</strong>
              <span>{{ tip.distanceKm ? `${tip.distanceKm}km` : '距离未知' }} · {{ tip.tip }}</span>
            </div>
          </div>

          <el-button v-if="item.routeId" type="primary" plain @click="$router.push(`/routes/${item.routeId}`)">查看路线详情</el-button>
        </article>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publicRouteRecommendations } from '@/api/public'
import type { RouteRecommendRequest, RouteRecommendResponse } from '@/types'

const interestOptions = ['自然风光', '满族文化', '民族团结', '亲子乡村', '非遗体验', '研学教育']
const durationOptions = ['半天', '1天', '2天1晚']
const crowdOptions = ['亲子家庭', '学生团队', '自驾游客', '文化游客', '摄影游客']
const seasonOptions = ['春季', '夏季', '秋季', '冬季', '全年']
const transportOptions = ['自驾', '公交/客运', '步行慢游', '团队大巴']

const form = reactive<RouteRecommendRequest>({
  interests: ['自然风光', '亲子乡村'],
  duration: '1天',
  crowd: '亲子家庭',
  season: '夏季',
  transport: '自驾'
})
const loading = ref(false)
const result = ref<RouteRecommendResponse>()

async function submit() {
  if (!form.interests.length) {
    ElMessage.warning('请选择至少一个兴趣方向')
    return
  }
  loading.value = true
  try {
    result.value = await publicRouteRecommendations({ ...form, interests: [...form.interests] })
  } finally {
    loading.value = false
  }
}
</script>
```

- [ ] **Step 2: Register route**

In `frontend/src/router/index.ts`, add the import:

```ts
import RouteRecommendView from '@/views/public/RouteRecommendView.vue'
```

Add this child route under `PublicLayout`:

```ts
{ path: 'recommend', component: RouteRecommendView },
```

- [ ] **Step 3: Run frontend build**

Run:

```bash
cd frontend
npm run build
```

Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add frontend/src/views/public/RouteRecommendView.vue frontend/src/router/index.ts
git commit -m "feat: add route recommendation page"
```

## Task 8: Navigation And Styling

**Files:**
- Modify: `frontend/src/layout/PublicLayout.vue`
- Modify: `frontend/src/views/public/RouteListView.vue`
- Modify: `frontend/src/styles/main.css`

- [ ] **Step 1: Add public nav entry**

In `frontend/src/layout/PublicLayout.vue`, add a router link beside existing public navigation items:

```vue
<router-link to="/recommend">智能推荐</router-link>
```

Place it near the existing route/AI links so visitors can discover it from the main navigation.

- [ ] **Step 2: Add route list entry button**

In `frontend/src/views/public/RouteListView.vue`, replace the toolbar with:

```vue
<div class="toolbar">
  <h1>旅游路线</h1>
  <el-button type="primary" @click="$router.push('/recommend')">帮我推荐路线</el-button>
</div>
```

- [ ] **Step 3: Add recommendation page styles**

Append to `frontend/src/styles/main.css`:

```css
.recommend-page {
  width: min(1180px, calc(100% - 32px));
  margin: 0 auto;
  padding: 32px 0 48px;
}

.recommend-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.recommend-header h1 {
  margin: 4px 0 0;
  font-size: 30px;
  line-height: 1.25;
}

.eyebrow {
  margin: 0;
  color: #557061;
  font-weight: 700;
}

.recommend-layout {
  display: grid;
  grid-template-columns: 340px minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.recommend-panel {
  display: grid;
  gap: 14px;
  padding: 20px;
  border: 1px solid #d9e2dc;
  border-radius: 8px;
  background: #fff;
}

.recommend-panel label {
  font-weight: 700;
  color: #21352b;
}

.choice-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.recommend-results {
  display: grid;
  gap: 16px;
}

.recommend-card {
  padding: 20px;
  border: 1px solid #d9e2dc;
  border-radius: 8px;
  background: #fff;
}

.recommend-card-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
}

.recommend-card h2 {
  margin: 10px 0 8px;
  font-size: 22px;
}

.recommend-card p {
  margin: 0;
  color: #52625a;
  line-height: 1.7;
}

.score {
  width: 56px;
  height: 56px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: #ecf6ef;
  color: #1f6b3a;
  font-size: 20px;
  font-weight: 800;
  flex: 0 0 auto;
}

.reason-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 16px 0;
}

.stop-list {
  display: grid;
  gap: 12px;
}

.stop-item {
  display: grid;
  grid-template-columns: 32px minmax(0, 1fr);
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  background: #f7faf8;
}

.stop-item > span {
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: #2f6f4e;
  color: #fff;
  font-weight: 800;
}

.stop-item a {
  color: #1d5138;
  font-weight: 800;
  text-decoration: none;
}

.stop-item small {
  color: #6c7a72;
}

.distance-list {
  display: grid;
  gap: 8px;
  margin: 16px 0;
  color: #53645b;
}

.distance-list div {
  display: flex;
  gap: 8px;
  align-items: center;
}

@media (max-width: 860px) {
  .recommend-header,
  .recommend-card-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .recommend-layout {
    grid-template-columns: 1fr;
  }
}
```

- [ ] **Step 4: Run frontend build**

Run:

```bash
cd frontend
npm run build
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add frontend/src/layout/PublicLayout.vue frontend/src/views/public/RouteListView.vue frontend/src/styles/main.css
git commit -m "feat: surface route recommendation entry"
```

## Task 9: End-To-End Verification

**Files:**
- No planned source edits unless verification exposes a bug.

- [ ] **Step 1: Run backend tests**

Run:

```bash
cd backend
mvn test
```

Expected: PASS.

- [ ] **Step 2: Run frontend build**

Run:

```bash
cd frontend
npm run build
```

Expected: PASS.

- [ ] **Step 3: Start backend**

Run with local database environment configured:

```bash
cd backend
mvn spring-boot:run
```

Expected: backend starts on `http://localhost:8080` without port or bean errors.

- [ ] **Step 4: Start frontend**

In another terminal:

```bash
cd frontend
npm run dev
```

Expected: frontend starts on `http://localhost:5173` or the next available Vite port.

- [ ] **Step 5: Manual API smoke test**

Run:

```bash
curl -s -X POST http://localhost:8080/api/public/route-recommendations \
  -H 'Content-Type: application/json' \
  -d '{"interests":["自然风光","亲子乡村"],"duration":"1天","crowd":"亲子家庭","season":"夏季","transport":"自驾"}'
```

Expected: JSON response has `code:200`, `data.items[0].matchScore`, `data.items[0].resourceStops`, and `data.items[0].recommendationText`.

- [ ] **Step 6: Manual UI smoke test**

Open `http://localhost:5173/recommend`, keep default preferences, click `生成推荐`.

Expected:

- Results render without console errors.
- Existing route cards show `查看路线详情`.
- Generated fallback, if returned, shows `定制推荐`.
- Stop list and distance tips are visible.

- [ ] **Step 7: Final commit if verification fixes were needed**

If Task 9 required source fixes:

```bash
git add <fixed-files>
git commit -m "fix: stabilize route recommendation verification"
```

If no fixes were needed, do not create an empty commit.

## Self-Review Notes

- Spec coverage: request fields, existing route ranking, dynamic fallback, distance tips, optional AI polishing, public API, frontend page, error behavior, and verification are all covered.
- Placeholder scan: the plan contains no unresolved markers or ambiguous implementation steps.
- Type consistency: backend uses `generated` because Java bean serialization for `boolean generated` exposes `generated`; frontend matches `generated`.
