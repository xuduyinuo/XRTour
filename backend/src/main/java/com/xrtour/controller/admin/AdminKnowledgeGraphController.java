package com.xrtour.controller.admin;

import com.xrtour.common.Result;
import com.xrtour.service.KnowledgeGraphService;
import com.xrtour.vo.KnowledgeGraphVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/knowledge/graph")
public class AdminKnowledgeGraphController {
    private final KnowledgeGraphService knowledgeGraphService;

    public AdminKnowledgeGraphController(KnowledgeGraphService knowledgeGraphService) {
        this.knowledgeGraphService = knowledgeGraphService;
    }

    @GetMapping("/full")
    public Result<KnowledgeGraphVO> fullGraph(@RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) String itemType,
                                              @RequestParam(required = false) String relationType) {
        return Result.ok(knowledgeGraphService.graph(false, keyword, itemType, relationType));
    }
}
