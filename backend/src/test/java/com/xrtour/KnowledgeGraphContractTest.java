package com.xrtour;

import com.xrtour.entity.KnowledgeItem;
import com.xrtour.entity.KnowledgeRelation;
import com.xrtour.service.impl.KnowledgeGraphAssembler;
import com.xrtour.vo.KnowledgeGraphVO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeGraphContractTest {
    @Test
    void graphAssemblerBuildsEnabledKnowledgeGraphWithCategoriesAndLinks() {
        KnowledgeItem center = item(9001L, "中华民族共同体意识", "COMMUNITY_THEME", "共同体,主题", 100, 1);
        KnowledgeItem story = item(9002L, "民族团结共建故事", "STORY_KNOWLEDGE", "民族团结,地方叙事", 90, 1);
        KnowledgeItem disabled = item(9003L, "停用知识", "STORY_KNOWLEDGE", "停用", 10, 0);
        KnowledgeRelation relation = relation(9101L, 9001L, 9002L, "THEME_SUPPORT", "支撑主题", 1);
        KnowledgeRelation disabledRelation = relation(9102L, 9001L, 9003L, "RELATED", "相关", 0);

        KnowledgeGraphVO graph = KnowledgeGraphAssembler.assemble(
                List.of(center, story, disabled),
                List.of(relation, disabledRelation),
                true,
                null,
                null,
                null);

        assertThat(graph.getNodes()).extracting(KnowledgeGraphVO.Node::getId)
                .containsExactlyInAnyOrder("K9001", "K9002");
        assertThat(graph.getLinks()).hasSize(1);
        assertThat(graph.getLinks().get(0).getSource()).isEqualTo("K9001");
        assertThat(graph.getLinks().get(0).getTarget()).isEqualTo("K9002");
        assertThat(graph.getCategories()).extracting(KnowledgeGraphVO.Category::getName)
                .contains("共同体主题", "地方故事");
    }

    @Test
    void graphAssemblerFiltersByKeywordAndKeepsConnectedRelations() {
        KnowledgeItem center = item(9001L, "中华民族共同体意识", "COMMUNITY_THEME", "共同体,主题", 100, 1);
        KnowledgeItem story = item(9002L, "民族团结共建故事", "STORY_KNOWLEDGE", "民族团结,地方叙事", 90, 1);
        KnowledgeItem heritage = item(9003L, "满族剪纸工坊文化解释", "CULTURE_KNOWLEDGE", "满族文化,非遗", 80, 1);

        KnowledgeGraphVO graph = KnowledgeGraphAssembler.assemble(
                List.of(center, story, heritage),
                List.of(
                        relation(9101L, 9001L, 9002L, "THEME_SUPPORT", "支撑主题", 1),
                        relation(9102L, 9001L, 9003L, "HERITAGE_LINK", "关联非遗", 1)
                ),
                true,
                "民族团结",
                null,
                null);

        assertThat(graph.getNodes()).extracting(KnowledgeGraphVO.Node::getName)
                .containsExactly("民族团结共建故事");
        assertThat(graph.getLinks()).isEmpty();
    }

    private KnowledgeItem item(Long id, String title, String itemType, String tags, Integer sort, Integer status) {
        KnowledgeItem item = new KnowledgeItem();
        item.setId(id);
        item.setTitle(title);
        item.setItemType(itemType);
        item.setSummary(title + "摘要");
        item.setTags(tags);
        item.setSort(sort);
        item.setStatus(status);
        return item;
    }

    private KnowledgeRelation relation(Long id, Long sourceId, Long targetId, String type, String label, Integer status) {
        KnowledgeRelation relation = new KnowledgeRelation();
        relation.setId(id);
        relation.setSourceItemId(sourceId);
        relation.setTargetItemId(targetId);
        relation.setRelationType(type);
        relation.setRelationLabel(label);
        relation.setDescription(label + "说明");
        relation.setStatus(status);
        return relation;
    }
}
