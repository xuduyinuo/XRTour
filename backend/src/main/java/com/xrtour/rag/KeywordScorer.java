package com.xrtour.rag;

import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.Set;

public final class KeywordScorer {
    private KeywordScorer() {
    }

    public static double score(String text, String question) {
        if (!StringUtils.hasText(text) || !StringUtils.hasText(question)) {
            return 0;
        }
        String compactText = normalize(text);
        double score = 0;
        for (String token : tokens(question)) {
            if (compactText.contains(token)) {
                score += Math.min(token.length(), 8);
            }
        }
        return score;
    }

    private static Set<String> tokens(String value) {
        String normalized = normalize(value);
        Set<String> tokens = new LinkedHashSet<>();
        for (String part : normalized.split("[，,。！？?、；;：:\\s]+")) {
            if (part.length() >= 2) {
                tokens.add(part);
            }
        }
        int[] sizes = {4, 3, 2};
        for (int size : sizes) {
            for (int i = 0; i + size <= normalized.length(); i++) {
                String token = normalized.substring(i, i + size);
                if (!token.matches("[的了有哪些什么请用句话介绍]+")) {
                    tokens.add(token);
                }
            }
        }
        return tokens;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "");
    }
}
