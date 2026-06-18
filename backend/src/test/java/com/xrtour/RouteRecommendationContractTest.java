package com.xrtour;

import com.xrtour.common.Result;
import com.xrtour.controller.publicapi.PublicRouteRecommendationController;
import com.xrtour.dto.RouteRecommendRequest;
import com.xrtour.vo.DistanceTipVO;
import com.xrtour.vo.RecommendedRouteVO;
import com.xrtour.vo.RecommendedStopVO;
import com.xrtour.vo.RouteRecommendResponse;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class RouteRecommendationContractTest {
    @Test
    void routeRecommendationServiceMarksSpringConstructorForInjection() throws NoSuchMethodException {
        java.lang.reflect.Constructor<com.xrtour.service.impl.RouteRecommendationServiceImpl> constructor =
                com.xrtour.service.impl.RouteRecommendationServiceImpl.class.getConstructor(
                        com.xrtour.mapper.TourRouteMapper.class,
                        com.xrtour.mapper.TourResourceMapper.class,
                        com.xrtour.mapper.RouteResourceMapper.class,
                        ObjectProvider.class,
                        String.class);

        assertThat(constructor.getAnnotation(Autowired.class)).isNotNull();
    }

    @Test
    void controllerReturnsServiceRecommendation() throws NoSuchMethodException {
        RouteRecommendRequest request = recommendationRequest(
                List.of("自然风光", "亲子乡村"), "1天", "亲子家庭", "夏季", "自驾");
        RouteRecommendResponse expected = new RouteRecommendResponse();
        expected.setRequestSummary("自然风光、亲子乡村 / 1天 / 亲子家庭 / 夏季 / 自驾");
        expected.setItems(List.of(new RecommendedRouteVO()));
        AtomicReference<RouteRecommendRequest> captured = new AtomicReference<>();

        PublicRouteRecommendationController controller = new PublicRouteRecommendationController(recommendationRequest -> {
            captured.set(recommendationRequest);
            return expected;
        });

        Result<RouteRecommendResponse> result = controller.recommend(request);

        RequestMapping classMapping = PublicRouteRecommendationController.class.getAnnotation(RequestMapping.class);
        Method recommendMethod = PublicRouteRecommendationController.class.getMethod("recommend", RouteRecommendRequest.class);

        assertThat(classMapping).isNotNull();
        assertThat(classMapping.value()).containsExactly("/api/public/route-recommendations");
        assertThat(recommendMethod.getAnnotation(PostMapping.class)).isNotNull();
        assertThat(recommendMethod.getParameterAnnotations()[0])
                .anyMatch(annotation -> annotation.annotationType().equals(jakarta.validation.Valid.class))
                .anyMatch(annotation -> annotation.annotationType().equals(RequestBody.class));
        assertThat(captured.get()).isSameAs(request);
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isSameAs(expected);
        assertThat(result.getData().getRequestSummary()).contains("自然风光");
    }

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

    @Test
    void scorerTreatsUnknownNeighborDistancesAsPartialTransportMatch() {
        RouteRecommendRequest walkingRequest = recommendationRequest(
                List.of(), "", "", "", "步行慢游");
        com.xrtour.entity.TourRoute route = route(
                4002L, "未知距离路线", "", "", "", "", "", "");
        List<com.xrtour.entity.TourResource> unknownDistanceResources = List.of(
                resource(3010L, "点位一", "SCENIC_SPOT", "", "", "", "", "39.895000"),
                resource(3011L, "点位二", "SCENIC_SPOT", "", "", "", "123.012000", "bad"));

        com.xrtour.recommendation.RouteRecommendationScorer.ScoreResult walkingScore =
                com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(walkingRequest, route, unknownDistanceResources);
        com.xrtour.recommendation.RouteRecommendationScorer.ScoreResult transitScore =
                com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(
                        recommendationRequest(List.of(), "", "", "", "公交/客运"),
                        route,
                        List.of(resource(3012L, "单点路线", "SCENIC_SPOT", "", "", "", "123.012000", "39.902000")));

        assertThat(walkingScore.score()).isLessThan(10);
        assertThat(walkingScore.reasons()).noneMatch(reason -> reason.contains("点位较近"));
        assertThat(transitScore.score()).isLessThan(8);
        assertThat(transitScore.reasons()).noneMatch(reason -> reason.contains("距离适中"));
    }

    @Test
    void scorerTreatsMixedNeighborDistancesAsInsufficientTransportData() {
        com.xrtour.entity.TourRoute route = route(
                4005L, "混合距离路线", "", "", "", "", "", "");
        List<com.xrtour.entity.TourResource> mixedDistanceResources = List.of(
                resource(3013L, "近距离点位一", "SCENIC_SPOT", "", "", "", "122.997000", "39.895000"),
                resource(3014L, "近距离点位二", "SCENIC_SPOT", "", "", "", "123.012000", "39.902000"),
                resource(3015L, "未知距离点位三", "SCENIC_SPOT", "", "", "", "bad", "39.910000"));

        com.xrtour.recommendation.RouteRecommendationScorer.ScoreResult walkingScore =
                com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(
                        recommendationRequest(List.of(), "", "", "", "步行慢游"),
                        route,
                        mixedDistanceResources);
        com.xrtour.recommendation.RouteRecommendationScorer.ScoreResult transitScore =
                com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(
                        recommendationRequest(List.of(), "", "", "", "公交/客运"),
                        route,
                        mixedDistanceResources);

        assertThat(walkingScore.score()).isLessThan(10);
        assertThat(walkingScore.reasons()).noneMatch(reason -> reason.contains("点位较近"));
        assertThat(transitScore.score()).isLessThan(8);
        assertThat(transitScore.reasons()).noneMatch(reason -> reason.contains("距离适中"));
    }

    @Test
    void scorerUsesAccurateReasonForYearRoundSeasonFallback() {
        RouteRecommendRequest request = recommendationRequest(
                List.of(), "", "", "冬季", "");
        com.xrtour.entity.TourRoute route = route(
                4003L, "全年体验路线", "", "", "", "", "", "全年");

        com.xrtour.recommendation.RouteRecommendationScorer.ScoreResult score =
                com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(request, route, List.of());

        assertThat(score.score()).isEqualTo(6);
        assertThat(score.reasons()).contains("季节适配：全年可游");
        assertThat(score.reasons()).doesNotContain("季节匹配：冬季");
    }

    @Test
    void scorerHandlesNullAndEmptyInputsWithoutThrowing() {
        assertThatCode(() -> com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(null, null, null))
                .doesNotThrowAnyException();
        assertThat(com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(null, null, null).score())
                .isZero();
        assertThatCode(() -> com.xrtour.recommendation.RouteRecommendationScorer.scoreResource(null, null))
                .doesNotThrowAnyException();
        assertThat(com.xrtour.recommendation.RouteRecommendationScorer.scoreResource(null, null))
                .isZero();

        RouteRecommendRequest request = recommendationRequest(null, null, null, null, null);
        com.xrtour.entity.TourRoute route = route(
                4004L, null, null, null, null, null, null, null);

        assertThatCode(() -> com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(
                request, route, java.util.Arrays.asList((com.xrtour.entity.TourResource) null)))
                .doesNotThrowAnyException();
        assertThat(com.xrtour.recommendation.RouteRecommendationScorer.scoreRoute(
                request, route, java.util.Arrays.asList((com.xrtour.entity.TourResource) null)).score())
                .isZero();
    }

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

    @Test
    void serviceKeepsRuleTextsWhenAiPolishingFailsAfterPartialSuccess() {
        RouteRecommendRequest request = recommendationRequest(
                List.of("自然风光"), "1天", "亲子家庭", "夏季", "自驾");
        com.xrtour.entity.TourRoute firstRoute = route(
                4101L, "山水亲子一日游", "自然风光",
                "山水、生态和亲子研学一日体验。",
                "上午山水游览，下午生态课堂。",
                "1天", "亲子家庭", "夏季");
        com.xrtour.entity.TourRoute secondRoute = route(
                4102L, "森林自然一日游", "自然风光",
                "森林、生态和家庭自然教育体验。",
                "上午森林步道，下午自然教育。",
                "1天", "亲子家庭", "夏季");
        List<com.xrtour.entity.TourResource> resources = List.of(
                resource(3101L, "仙人洞山水课堂", "SCENIC_SPOT", "山水,生态,自然", "亲子家庭", "夏季", "122.982000", "39.884000"),
                resource(3102L, "仙人洞森林步道", "SCENIC_SPOT", "森林,生态,自然", "亲子家庭", "夏季", "122.985000", "39.886000"));
        FailingAiRouteRecommendationService service = new FailingAiRouteRecommendationService(
                List.of(firstRoute, secondRoute), resources);

        RouteRecommendResponse response = service.recommend(request);

        assertThat(response.isAiEnhanced()).isFalse();
        assertThat(response.getItems()).hasSize(2);
        assertThat(response.getItems())
                .extracting(RecommendedRouteVO::getRecommendationText)
                .allMatch(text -> text.contains("主题聚焦自然风光"));
        assertThat(response.getItems())
                .extracting(RecommendedRouteVO::getRecommendationText)
                .noneMatch(text -> text.contains("AI polished"));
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

    static class TestableRouteRecommendationService extends com.xrtour.service.impl.RouteRecommendationServiceImpl {
        private final List<com.xrtour.entity.TourRoute> routes;
        private final List<com.xrtour.entity.TourResource> resources;

        TestableRouteRecommendationService(List<com.xrtour.entity.TourRoute> routes, List<com.xrtour.entity.TourResource> resources) {
            super(null, null, null, null, null, "");
            this.routes = routes;
            this.resources = resources;
        }

        TestableRouteRecommendationService(List<com.xrtour.entity.TourRoute> routes,
                                           List<com.xrtour.entity.TourResource> resources,
                                           ObjectProvider<ChatModel> chatModelProvider,
                                           String apiKey) {
            super(null, null, null, chatModelProvider, null, apiKey);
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

    static class FailingAiRouteRecommendationService extends TestableRouteRecommendationService {
        private int polishCalls;

        FailingAiRouteRecommendationService(List<com.xrtour.entity.TourRoute> routes, List<com.xrtour.entity.TourResource> resources) {
            super(routes, resources, chatModelProvider(), "test-api-key");
        }

        @Override
        protected String polishRecommendationText(ChatClient chatClient, RouteRecommendRequest request, RecommendedRouteVO route) {
            polishCalls++;
            if (polishCalls == 2) {
                throw new IllegalStateException("AI failed");
            }
            return "AI polished " + route.getName();
        }
    }

    private static ChatModel fakeChatModel() {
        return (ChatModel) Proxy.newProxyInstance(
                ChatModel.class.getClassLoader(),
                new Class<?>[]{ChatModel.class},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass().equals(Object.class)) {
                        return switch (method.getName()) {
                            case "toString" -> "fakeChatModel";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> null;
                        };
                    }
                    if ("getDefaultOptions".equals(method.getName())) {
                        return null;
                    }
                    throw new UnsupportedOperationException("ChatModel should not be called directly in this test");
                });
    }

    @SuppressWarnings("unchecked")
    private static ObjectProvider<ChatModel> chatModelProvider() {
        ObjectProvider<ChatModel> provider = org.mockito.Mockito.mock(ObjectProvider.class);
        org.mockito.Mockito.when(provider.getIfAvailable()).thenReturn(fakeChatModel());
        return provider;
    }
}
