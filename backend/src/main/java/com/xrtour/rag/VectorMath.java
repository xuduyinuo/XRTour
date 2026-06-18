package com.xrtour.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xrtour.entity.KnowledgeEmbedding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class VectorMath {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private VectorMath() {
    }

    public static List<KnowledgeMatch> rankByCosine(List<KnowledgeEmbedding> embeddings, double[] queryVector, int limit) {
        return embeddings.stream()
                .map(embedding -> new KnowledgeMatch(
                        embedding.getItemId(),
                        embedding.getChunkText(),
                        cosine(parseVector(embedding.getEmbeddingJson()), queryVector)))
                .sorted(Comparator.comparing(KnowledgeMatch::getScore).reversed())
                .limit(limit)
                .toList();
    }

    public static String toJson(float[] vector) {
        List<Double> values = new ArrayList<>(vector.length);
        for (float item : vector) {
            values.add((double) item);
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(values);
        } catch (Exception e) {
            throw new IllegalArgumentException("向量序列化失败", e);
        }
    }

    private static double[] parseVector(String value) {
        try {
            List<Double> values = OBJECT_MAPPER.readValue(value, new TypeReference<>() {
            });
            double[] vector = new double[values.size()];
            for (int i = 0; i < values.size(); i++) {
                vector[i] = values.get(i);
            }
            return vector;
        } catch (Exception e) {
            return new double[0];
        }
    }

    private static double cosine(double[] a, double[] b) {
        if (a.length == 0 || b.length == 0 || a.length != b.length) {
            return 0;
        }
        double dot = 0;
        double aNorm = 0;
        double bNorm = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            aNorm += a[i] * a[i];
            bNorm += b[i] * b[i];
        }
        if (aNorm == 0 || bNorm == 0) {
            return 0;
        }
        return dot / (Math.sqrt(aNorm) * Math.sqrt(bNorm));
    }
}
