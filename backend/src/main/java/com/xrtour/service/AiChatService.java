package com.xrtour.service;

import com.xrtour.dto.AiChatRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface AiChatService {
    SseEmitter stream(AiChatRequest request, HttpServletRequest servletRequest);
}
