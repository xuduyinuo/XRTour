package com.xrtour.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xrtour.config.AiProperties;
import com.xrtour.dto.AiChatRequest;
import com.xrtour.entity.AiChatLog;
import com.xrtour.entity.User;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.rag.RagPromptBuilder;
import com.xrtour.security.SecurityUtils;
import com.xrtour.service.AiChatLogService;
import com.xrtour.service.AiChatService;
import com.xrtour.service.KnowledgeEmbeddingService;
import com.xrtour.vo.KnowledgeSourceVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AiChatServiceImpl implements AiChatService {
    private final ObjectProvider<ChatModel> chatModelProvider;
    private final KnowledgeEmbeddingService knowledgeEmbeddingService;
    private final AiChatLogService aiChatLogService;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public AiChatServiceImpl(ObjectProvider<ChatModel> chatModelProvider,
                             KnowledgeEmbeddingService knowledgeEmbeddingService,
                             AiChatLogService aiChatLogService,
                             AiProperties aiProperties,
                             ObjectMapper objectMapper,
                             @Value("${spring.ai.dashscope.api-key:}") String apiKey) {
        this.chatModelProvider = chatModelProvider;
        this.knowledgeEmbeddingService = knowledgeEmbeddingService;
        this.aiChatLogService = aiChatLogService;
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
    }

    @Override
    public SseEmitter stream(AiChatRequest request, HttpServletRequest servletRequest) {
        SseEmitter emitter = new SseEmitter(120_000L);
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        if (!StringUtils.hasText(apiKey) || chatModel == null) {
            sendAndComplete(emitter, "error", "未配置百炼 API Key，请设置 BAILIAN_API_KEY");
            return emitter;
        }

        List<KnowledgeItem> contextItems = knowledgeEmbeddingService.matchedItems(
                request.getQuestion(),
                Math.max(1, aiProperties.getMaxContextItems()));
        List<KnowledgeSourceVO> sources = contextItems.stream()
                .map(item -> new KnowledgeSourceVO(item.getId(), item.getTitle(), item.getResourceId(), item.getSummary(), item.getSourceName(), null))
                .toList();
        StringBuilder answer = new StringBuilder();
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        String sessionId = StringUtils.hasText(request.getSessionId()) ? request.getSessionId() : UUID.randomUUID().toString();
        User currentUser = SecurityUtils.currentUserOrNull();
        send(emitter, "session", sessionId);

        chatClient.prompt()
                .system(RagPromptBuilder.buildSystemPrompt())
                .user(RagPromptBuilder.buildUserPrompt(request.getQuestion(), contextItems))
                .stream()
                .content()
                .subscribe(delta -> {
                    answer.append(delta);
                    send(emitter, "answer_delta", delta);
                }, error -> {
                    send(emitter, "error", "AI 服务暂时不可用：" + error.getMessage());
                    emitter.complete();
                }, () -> {
                    send(emitter, "sources", sources);
                    send(emitter, "done", "done");
                    saveLog(request, servletRequest, sessionId, currentUser, answer.toString(), sources);
                    emitter.complete();
                });

        return emitter;
    }

    private void saveLog(AiChatRequest request, HttpServletRequest servletRequest, String sessionId, User user, String answer, List<KnowledgeSourceVO> sources) {
        AiChatLog log = new AiChatLog();
        log.setSessionId(sessionId);
        log.setQuestion(request.getQuestion());
        log.setAnswer(answer);
        log.setMatchedItemIds(sources.stream().map(source -> String.valueOf(source.getId())).collect(Collectors.joining(",")));
        try {
            log.setSourceSnapshot(objectMapper.writeValueAsString(sources));
        } catch (Exception ignored) {
            log.setSourceSnapshot("[]");
        }
        log.setIp(servletRequest.getRemoteAddr());
        if (user != null) {
            log.setUserId(user.getId());
        }
        aiChatLogService.save(log);
    }

    private void sendAndComplete(SseEmitter emitter, String event, Object data) {
        send(emitter, event, data);
        emitter.complete();
    }

    private void send(SseEmitter emitter, String event, Object data) {
        try {
            emitter.send(SseEmitter.event().name(event).data(data));
        } catch (IOException ignored) {
            emitter.complete();
        }
    }
}
