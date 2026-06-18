package com.xrtour.controller.admin;

import com.xrtour.common.Result;
import com.xrtour.service.KnowledgeEmbeddingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/knowledge/embeddings")
public class AdminKnowledgeEmbeddingController {
    private final KnowledgeEmbeddingService knowledgeEmbeddingService;

    public AdminKnowledgeEmbeddingController(KnowledgeEmbeddingService knowledgeEmbeddingService) {
        this.knowledgeEmbeddingService = knowledgeEmbeddingService;
    }

    @PostMapping("/rebuild")
    public Result<Map<String, Integer>> rebuild() {
        return Result.ok(Map.of("count", knowledgeEmbeddingService.rebuild()));
    }
}
