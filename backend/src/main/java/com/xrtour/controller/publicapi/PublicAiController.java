package com.xrtour.controller.publicapi;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.common.Result;
import com.xrtour.dto.AiChatRequest;
import com.xrtour.entity.AiChatLog;
import com.xrtour.entity.User;
import com.xrtour.security.SecurityUtils;
import com.xrtour.service.AiChatLogService;
import com.xrtour.service.AiChatService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/public/ai")
public class PublicAiController {
    private final AiChatService aiChatService;
    private final AiChatLogService aiChatLogService;

    public PublicAiController(AiChatService aiChatService, AiChatLogService aiChatLogService) {
        this.aiChatService = aiChatService;
        this.aiChatLogService = aiChatLogService;
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@Valid @RequestBody AiChatRequest request, HttpServletRequest servletRequest) {
        return aiChatService.stream(request, servletRequest);
    }

    @GetMapping("/chat/history")
    public Result<List<AiChatLog>> history(@RequestParam(required = false) String sessionId) {
        User user = SecurityUtils.currentUserOrNull();
        if (user == null && !StringUtils.hasText(sessionId)) {
            return Result.ok(Collections.emptyList());
        }
        List<AiChatLog> logs = aiChatLogService.list(Wrappers.<AiChatLog>lambdaQuery()
                .eq(user != null, AiChatLog::getUserId, user == null ? null : user.getId())
                .eq(StringUtils.hasText(sessionId), AiChatLog::getSessionId, sessionId)
                .isNull(user == null, AiChatLog::getUserId)
                .orderByAsc(AiChatLog::getCreateTime)
                .last("LIMIT 100"));
        return Result.ok(logs);
    }
}
