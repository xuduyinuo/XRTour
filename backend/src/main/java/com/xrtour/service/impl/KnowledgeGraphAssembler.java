package com.xrtour.service.impl;

import com.xrtour.entity.KnowledgeItem;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.vo.KnowledgeGraphVO;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class KnowledgeGraphAssembler {
    private KnowledgeGraphAssembler() {
    }

    public static KnowledgeGraphVO assemble(List<KnowledgeItem> items,
                                            List<KnowledgeRelation> relations,
                                            boolean enabledOnly,
                                            String keyword,
                                            String itemType,
                                            String relationType) {
        Predicate<KnowledgeItem> itemPredicate = item -> (!enabledOnly || Integer.valueOf(1).equals(item.getStatus()))
                && matchesKeyword(item, keyword)
                && (!StringUtils.hasText(itemType) || itemType.equals(item.getItemType()));
        List<KnowledgeItem> filteredItems = items.stream()
                .filter(itemPredicate)
                .sorted(Comparator.comparing(KnowledgeItem::getSort, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(KnowledgeItem::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        Set<Long> itemIds = filteredItems.stream().map(KnowledgeItem::getId).collect(Collectors.toCollection(LinkedHashSet::new));
        List<KnowledgeRelation> filteredRelations = relations.stream()
                .filter(relation -> (!enabledOnly || Integer.valueOf(1).equals(relation.getStatus()))
                        && itemIds.contains(relation.getSourceItemId())
                        && itemIds.contains(relation.getTargetItemId())
                        && (!StringUtils.hasText(relationType) || relationType.equals(relation.getRelationType())))
                .toList();
        Map<String, Integer> categoryIndex = new LinkedHashMap<>();
        List<KnowledgeGraphVO.Node> nodes = new ArrayList<>();
        for (KnowledgeItem item : filteredItems) {
            String categoryName = categoryName(item.getItemType());
            int index = categoryIndex.computeIfAbsent(categoryName, ignored -> categoryIndex.size());
            nodes.add(new KnowledgeGraphVO.Node(
                    nodeId(item.getId()),
                    item.getId(),
                    item.getTitle(),
                    item.getItemType(),
                    categoryName,
                    index,
                    item.getSummary(),
                    item.getTags(),
                    item.getResourceId(),
                    item.getStatus(),
                    symbolSize(item)));
        }
        List<KnowledgeGraphVO.Category> categories = categoryIndex.keySet().stream()
                .map(KnowledgeGraphVO.Category::new)
                .toList();
        List<KnowledgeGraphVO.Link> links = filteredRelations.stream()
                .map(relation -> new KnowledgeGraphVO.Link(
                        "R" + relation.getId(),
                        relation.getId(),
                        nodeId(relation.getSourceItemId()),
                        nodeId(relation.getTargetItemId()),
                        relation.getRelationType(),
                        relation.getRelationLabel(),
                        relation.getDescription(),
                        relation.getStatus()))
                .toList();
        return new KnowledgeGraphVO(categories, nodes, links);
    }

    private static boolean matchesKeyword(KnowledgeItem item, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        String value = keyword.toLowerCase(Locale.ROOT);
        return contains(item.getTitle(), value)
                || contains(item.getSummary(), value)
                || contains(item.getContent(), value)
                || contains(item.getCulturalMeaning(), value)
                || contains(item.getTourismValue(), value)
                || contains(item.getTags(), value);
    }

    private static boolean contains(String source, String value) {
        return source != null && source.toLowerCase(Locale.ROOT).contains(value);
    }

    private static String nodeId(Long id) {
        return "K" + id;
    }

    private static int symbolSize(KnowledgeItem item) {
        String type = item.getItemType();
        if ("COMMUNITY_THEME".equals(type)) {
            return 64;
        }
        if ("ROUTE_KNOWLEDGE".equals(type)) {
            return 52;
        }
        return 44;
    }

    private static String categoryName(String itemType) {
        if ("COMMUNITY_THEME".equals(itemType)) {
            return "共同体主题";
        }
        if ("STORY_KNOWLEDGE".equals(itemType)) {
            return "地方故事";
        }
        if ("CULTURE_KNOWLEDGE".equals(itemType)) {
            return "文化知识";
        }
        if ("ROUTE_KNOWLEDGE".equals(itemType)) {
            return "研学路线";
        }
        if ("RESOURCE_KNOWLEDGE".equals(itemType)) {
            return "文旅资源";
        }
        return "知识条目";
    }
}
