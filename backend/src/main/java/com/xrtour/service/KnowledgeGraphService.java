package com.xrtour.service;

import com.xrtour.vo.KnowledgeGraphVO;

public interface KnowledgeGraphService {
    KnowledgeGraphVO graph(boolean enabledOnly, String keyword, String itemType, String relationType);
}
