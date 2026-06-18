package com.xrtour.rag;

import com.xrtour.entity.KnowledgeItem;

import java.util.List;
import java.util.stream.Collectors;

public final class RagPromptBuilder {
    private RagPromptBuilder() {
    }

    public static String buildSystemPrompt() {
        return "你是仙人洞镇文旅知识服务助手。回答必须忠实依据本地知识库，"
                + "不要编造景点、历史事件、民族习俗或游览建议。";
    }

    public static String buildUserPrompt(String question, List<KnowledgeItem> contextItems) {
        String context = contextItems.stream()
                .map(RagPromptBuilder::formatItem)
                .collect(Collectors.joining("\n\n"));
        if (context.isBlank()) {
            context = "暂无命中的本地知识库资料。";
        }
        return """
                只能基于以下仙人洞镇本地知识库资料回答用户问题。
                如果资料不足，请明确说明“资料不足，暂无法确定”，并给出可继续查询的方向。
                回答应适合游客阅读，兼顾文化内涵和旅游价值。

                【本地知识库资料】
                %s

                【用户问题】
                %s
                """.formatted(context, question);
    }

    private static String formatItem(KnowledgeItem item) {
        return """
                标题：%s
                摘要：%s
                内容：%s
                文化内涵：%s
                旅游价值：%s
                标签：%s
                来源：%s
                """.formatted(
                safe(item.getTitle()),
                safe(item.getSummary()),
                safe(item.getContent()),
                safe(item.getCulturalMeaning()),
                safe(item.getTourismValue()),
                safe(item.getTags()),
                safe(item.getSourceName()));
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
