package com.xrtour.recommendation;

import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.entity.TourResource;
import com.xrtour.entity.TourRoute;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class RouteRecommendationScorer {
    private RouteRecommendationScorer() {
    }

    public record ScoreResult(int score, List<String> reasons) {
    }

    public static ScoreResult scoreRoute(RouteRecommendRequest request, TourRoute route, List<TourResource> resources) {
        if (request == null || route == null) {
            return new ScoreResult(0, List.of());
        }
        int score = 0;
        List<String> reasons = new ArrayList<>();
        List<TourResource> routeResources = safeResources(resources);
        String routeText = join(route.getName(), route.getTheme(), route.getSummary(), route.getDetail());
        String resourceText = routeResources.stream()
                .map(resource -> join(resource.getName(), resource.getResourceType(), resource.getSummary(), resource.getDetail(), resource.getCulturalTags()))
                .reduce("", (left, right) -> left + " " + right);

        List<String> matchedInterests = safeInterests(request).stream()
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

        String crowdText = join(route.getSuitableCrowd(), routeResources.stream().map(TourResource::getSuitableCrowd).reduce("", (left, right) -> left + " " + right));
        if (containsAny(crowdText, request.getCrowd(), crowdAliases(request.getCrowd()))) {
            score += 15;
            reasons.add("适合人群：" + request.getCrowd());
        }

        String seasonText = join(route.getRecommendSeason(), routeResources.stream().map(TourResource::getRecommendSeason).reduce("", (left, right) -> left + " " + right));
        boolean requestedSeasonMatched = containsAny(seasonText, request.getSeason());
        boolean yearRoundMatched = containsAny(seasonText, "全年");
        if (requestedSeasonMatched) {
            score += 10;
            reasons.add("季节匹配：" + request.getSeason());
        } else if (yearRoundMatched) {
            score += 6;
            reasons.add("季节适配：全年可游");
        }

        TransportMatch transportMatch = transportMatch(request.getTransport(), routeResources);
        score += transportMatch.score();
        if (transportMatch.score() > 0) {
            reasons.add("交通方式提示：" + transportReason(request.getTransport(), transportMatch));
        }

        return new ScoreResult(Math.min(100, score), reasons);
    }

    public static int scoreResource(RouteRecommendRequest request, TourResource resource) {
        if (request == null || resource == null) {
            return 0;
        }
        int score = 0;
        String text = join(resource.getName(), resource.getResourceType(), resource.getSummary(), resource.getDetail(), resource.getCulturalTags());
        for (String interest : safeInterests(request)) {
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

    private record TransportMatch(int score, boolean unknownDistance) {
    }

    private record NeighborDistanceSummary(boolean hasCompleteDistance, double maxDistance) {
    }

    private static TransportMatch transportMatch(String transport, List<TourResource> resources) {
        if (!StringUtils.hasText(transport)) {
            return new TransportMatch(0, false);
        }
        if (transport.contains("自驾") || transport.contains("团队大巴")) {
            return new TransportMatch(10, false);
        }
        NeighborDistanceSummary distanceSummary = neighborDistanceSummary(resources);
        if (transport.contains("步行")) {
            if (!distanceSummary.hasCompleteDistance()) {
                return new TransportMatch(3, true);
            }
            return new TransportMatch(distanceSummary.maxDistance() <= 3 ? 10 : 4, false);
        }
        if (transport.contains("公交") || transport.contains("客运")) {
            if (!distanceSummary.hasCompleteDistance()) {
                return new TransportMatch(3, true);
            }
            return new TransportMatch(distanceSummary.maxDistance() <= 10 ? 8 : 3, false);
        }
        return new TransportMatch(5, false);
    }

    private static String transportReason(String transport, TransportMatch match) {
        if (match.unknownDistance()) {
            return "距离信息不足，建议确认交通安排";
        }
        if (transport.contains("自驾") || transport.contains("团队大巴")) {
            return "该交通方式适合串联多个点位";
        }
        if (transport.contains("步行")) {
            return match.score() >= 8 ? "点位较近，适合慢游" : "部分点位较分散，建议减少停留点";
        }
        if (transport.contains("公交") || transport.contains("客运")) {
            return match.score() >= 8 ? "点位距离适中，建议预留换乘时间" : "点位较远，建议确认交通安排";
        }
        return "可按实际交通条件调整";
    }

    private static NeighborDistanceSummary neighborDistanceSummary(List<TourResource> resources) {
        if (resources.size() < 2) {
            return new NeighborDistanceSummary(false, 0);
        }
        double max = 0;
        for (int i = 0; i < resources.size() - 1; i++) {
            TourResource current = resources.get(i);
            TourResource next = resources.get(i + 1);
            Double distance = DistanceCalculator.distanceKm(current.getLongitude(), current.getLatitude(), next.getLongitude(), next.getLatitude());
            if (distance == null) {
                return new NeighborDistanceSummary(false, max);
            }
            max = Math.max(max, distance);
        }
        return new NeighborDistanceSummary(true, max);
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
        return String.join(" ", Arrays.stream(values).filter(StringUtils::hasText).toList());
    }

    private static List<TourResource> safeResources(List<TourResource> resources) {
        if (resources == null) {
            return List.of();
        }
        return resources.stream().filter(resource -> resource != null).toList();
    }

    private static List<String> safeInterests(RouteRecommendRequest request) {
        if (request == null || request.getInterests() == null) {
            return List.of();
        }
        return request.getInterests().stream().filter(StringUtils::hasText).toList();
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
