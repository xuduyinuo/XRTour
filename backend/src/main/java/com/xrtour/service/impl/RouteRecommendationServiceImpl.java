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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    @Autowired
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
                .sorted(Comparator.comparing(
                        RecommendedRouteVO::getMatchScore,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(3)
                .toList();
        response.setItems(new ArrayList<>(ranked));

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

        response.setAiEnhanced(polishWithAiIfAvailable(request, response.getItems()));
        return response;
    }

    protected List<TourRoute> enabledRoutes() {
        if (tourRouteMapper == null) {
            return List.of();
        }
        return tourRouteMapper.selectList(Wrappers.<TourRoute>lambdaQuery()
                .eq(TourRoute::getStatus, 1)
                .orderByDesc(TourRoute::getSort)
                .orderByDesc(TourRoute::getCreateTime));
    }

    protected List<TourResource> enabledResources() {
        if (tourResourceMapper == null) {
            return List.of();
        }
        return tourResourceMapper.selectList(Wrappers.<TourResource>lambdaQuery()
                .eq(TourResource::getStatus, 1)
                .orderByDesc(TourResource::getSort)
                .orderByDesc(TourResource::getCreateTime));
    }

    protected List<TourResource> resourcesForRoute(Long routeId) {
        if (routeResourceMapper == null || tourResourceMapper == null || routeId == null) {
            return List.of();
        }
        List<Long> resourceIds = routeResourceMapper.selectList(Wrappers.<RouteResource>lambdaQuery()
                        .eq(RouteResource::getRouteId, routeId)
                        .orderByAsc(RouteResource::getSort))
                .stream()
                .map(RouteResource::getResourceId)
                .filter(Objects::nonNull)
                .toList();
        if (resourceIds.isEmpty()) {
            return List.of();
        }
        Map<Long, TourResource> byId = tourResourceMapper.selectBatchIds(resourceIds).stream()
                .collect(Collectors.toMap(TourResource::getId, Function.identity(), (left, right) -> left));
        return resourceIds.stream().map(byId::get).filter(Objects::nonNull).toList();
    }

    private RecommendedRouteVO buildExistingRecommendation(RouteRecommendRequest request,
                                                           TourRoute route,
                                                           List<TourResource> resources) {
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
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing((TourResource resource) ->
                        RouteRecommendationScorer.scoreResource(request, resource)).reversed())
                .filter(resource -> RouteRecommendationScorer.scoreResource(request, resource) > 0)
                .limit(stopLimit(request == null ? null : request.getDuration()))
                .toList();
        if (selected.size() < 2) {
            return null;
        }

        List<TourResource> ordered = orderByNearestNeighbor(selected);
        RecommendedRouteVO vo = new RecommendedRouteVO();
        vo.setName("为你定制的仙人洞镇" + firstInterest(request) + "路线");
        vo.setTheme(String.join("、", safeInterests(request)));
        vo.setSummary("根据你的兴趣、时长、人群、季节和交通方式生成的临时推荐路线。");
        vo.setDuration(request == null ? null : request.getDuration());
        vo.setSuitableCrowd(request == null ? null : request.getCrowd());
        vo.setRecommendSeason(request == null ? null : request.getSeason());
        vo.setMatchScore(Math.min(88, 55 + ordered.size() * 8));
        vo.setMatchReasons(List.of(
                "按兴趣组合资源：" + String.join("、", safeInterests(request)),
                "适合人群：" + nullSafe(request == null ? null : request.getCrowd()),
                "交通方式：" + nullSafe(request == null ? null : request.getTransport())));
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
                        Double distance = DistanceCalculator.distanceKm(
                                current.getLongitude(),
                                current.getLatitude(),
                                resource.getLongitude(),
                                resource.getLatitude());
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
        List<TourResource> safeResources = resources == null ? List.of() : resources.stream().filter(Objects::nonNull).toList();
        for (int i = 0; i < safeResources.size(); i++) {
            TourResource resource = safeResources.get(i);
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
        List<TourResource> safeResources = resources == null ? List.of() : resources.stream().filter(Objects::nonNull).toList();
        List<DistanceTipVO> tips = new ArrayList<>();
        for (int i = 0; i < safeResources.size() - 1; i++) {
            TourResource current = safeResources.get(i);
            TourResource next = safeResources.get(i + 1);
            tips.add(DistanceCalculator.between(
                    current.getId(),
                    current.getLongitude(),
                    current.getLatitude(),
                    next.getId(),
                    next.getLongitude(),
                    next.getLatitude()));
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
        return route.getName() + "适合" + nullSafe(request == null ? null : request.getCrowd())
                + "，可围绕" + firstStop + "展开游览，主题聚焦"
                + String.join("、", safeInterests(request)) + "。";
    }

    private boolean polishWithAiIfAvailable(RouteRecommendRequest request, List<RecommendedRouteVO> routes) {
        ChatModel chatModel = chatModelProvider == null ? null : chatModelProvider.getIfAvailable();
        if (!StringUtils.hasText(apiKey) || chatModel == null) {
            return false;
        }
        ChatClient chatClient;
        try {
            chatClient = ChatClient.builder(chatModel).build();
        } catch (Exception ignored) {
            return false;
        }
        List<String> polishedTexts = new ArrayList<>();
        for (RecommendedRouteVO route : routes) {
            try {
                polishedTexts.add(polishRecommendationText(chatClient, request, route));
            } catch (Exception ignored) {
                return false;
            }
        }
        boolean changed = false;
        for (int i = 0; i < routes.size(); i++) {
            String text = polishedTexts.get(i);
            if (StringUtils.hasText(text)) {
                routes.get(i).setRecommendationText(text.trim());
                changed = true;
            }
        }
        return changed;
    }

    protected String polishRecommendationText(ChatClient chatClient,
                                              RouteRecommendRequest request,
                                              RecommendedRouteVO route) {
        return chatClient.prompt()
                .system("你是仙人洞镇文旅路线推荐助手。只能基于输入信息说明适合谁、看什么、怎么组合、文化主题是什么。不要编造票价、营业时间、交通班次或实时路况。")
                .user(aiPrompt(request, route))
                .call()
                .content();
    }

    private String aiPrompt(RouteRecommendRequest request, RecommendedRouteVO route) {
        String stops = route.getResourceStops().stream()
                .map(stop -> stop.getSort() + ". " + stop.getName() + "：" + nullSafe(stop.getSummary())
                        + "，标签：" + nullSafe(stop.getCulturalTags()))
                .collect(Collectors.joining("\n"));
        return "游客偏好：" + summary(request) + "\n"
                + "路线：" + route.getName() + "\n"
                + "推荐原因：" + String.join("；", route.getMatchReasons()) + "\n"
                + "节点：\n" + stops + "\n"
                + "请用 120 字以内中文说明推荐理由。";
    }

    private String summary(RouteRecommendRequest request) {
        return String.join("、", safeInterests(request)) + " / "
                + nullSafe(request == null ? null : request.getDuration()) + " / "
                + nullSafe(request == null ? null : request.getCrowd()) + " / "
                + nullSafe(request == null ? null : request.getSeason()) + " / "
                + nullSafe(request == null ? null : request.getTransport());
    }

    private String firstInterest(RouteRecommendRequest request) {
        return safeInterests(request).stream().findFirst().orElse("文旅体验");
    }

    private List<String> safeInterests(RouteRecommendRequest request) {
        if (request == null || request.getInterests() == null) {
            return List.of();
        }
        return request.getInterests().stream().filter(StringUtils::hasText).toList();
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
