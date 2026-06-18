package com.xrtour;

import com.xrtour.entity.KnowledgeEmbedding;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.rag.KnowledgeMatch;
import com.xrtour.rag.KeywordScorer;
import com.xrtour.rag.RagPromptBuilder;
import com.xrtour.rag.VectorMath;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeModuleContractTest {
    @Test
    void knowledgeItemStoresStructuredCultureAndTourismFields() {
        KnowledgeItem item = new KnowledgeItem();
        item.setTitle("仙人洞满族剪纸工坊");
        item.setItemType("HERITAGE");
        item.setSummary("满族剪纸纹样与手作体验");
        item.setCulturalMeaning("承载满族纹样审美和民俗记忆");
        item.setTourismValue("适合亲子和研学团队半日体验");
        item.setTags("满族文化,非遗,研学");
        item.setSourceName("地方宣传资料");
        item.setStatus(1);

        assertThat(item.getTitle()).contains("剪纸");
        assertThat(item.getCulturalMeaning()).contains("满族");
        assertThat(item.getTourismValue()).contains("研学");
        assertThat(item.getTags()).contains("非遗");
        assertThat(item.getStatus()).isEqualTo(1);
    }

    @Test
    void vectorSimilarityRanksClosestKnowledgeFirst() {
        KnowledgeEmbedding heritage = embedding(1L, 101L, "满族剪纸文化", "[1.0,0.0,0.0]");
        KnowledgeEmbedding wetland = embedding(2L, 102L, "湿地观鸟科普", "[0.0,1.0,0.0]");

        List<KnowledgeMatch> matches = VectorMath.rankByCosine(List.of(heritage, wetland), new double[]{0.9, 0.1, 0.0}, 2);

        assertThat(matches).hasSize(2);
        assertThat(matches.get(0).getItemId()).isEqualTo(101L);
        assertThat(matches.get(0).getScore()).isGreaterThan(matches.get(1).getScore());
    }

    @Test
    void ragPromptRequiresLocalKnowledgeAndUncertaintyNotice() {
        KnowledgeItem item = new KnowledgeItem();
        item.setTitle("民族文化非遗体验线");
        item.setSummary("听故事、做手作、看民俗");
        item.setContent("串联民族团结故事、剪纸工坊和婚俗展示馆。");

        String prompt = RagPromptBuilder.buildUserPrompt("适合体验满族文化的内容有哪些？", List.of(item));

        assertThat(prompt).contains("只能基于以下仙人洞镇本地知识库资料回答");
        assertThat(prompt).contains("资料不足");
        assertThat(prompt).contains("民族文化非遗体验线");
    }

    @Test
    void keywordScorerMatchesChineseCompoundQuestion() {
        double score = KeywordScorer.score(
                "仙人洞满族剪纸工坊展示满族剪纸纹样与手作体验，适合非遗研学。",
                "请用三句话介绍满族剪纸工坊");

        assertThat(score).isGreaterThan(0);
    }

    private KnowledgeEmbedding embedding(Long id, Long itemId, String text, String vector) {
        KnowledgeEmbedding embedding = new KnowledgeEmbedding();
        embedding.setId(id);
        embedding.setItemId(itemId);
        embedding.setChunkText(text);
        embedding.setEmbeddingJson(vector);
        return embedding;
    }
}
