package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xrtour.common.PageResult;
import com.xrtour.common.Result;
import com.xrtour.entity.AiChatLog;
import com.xrtour.entity.User;
import com.xrtour.service.AiChatLogService;
import com.xrtour.service.UserService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/ai/chat-logs")
public class AdminAiChatLogController {
    private final AiChatLogService aiChatLogService;
    private final UserService userService;
    private final ObjectMapper objectMapper;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AdminAiChatLogController(AiChatLogService aiChatLogService, UserService userService, ObjectMapper objectMapper) {
        this.aiChatLogService = aiChatLogService;
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public Result<PageResult<AiChatLog>> list(@RequestParam(defaultValue = "1") long current,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String userName,
                                              @RequestParam(required = false) String sessionId) {
        List<AiChatLog> sessions = groupedSessions(userName, sessionId);
        int from = (int) Math.min(Math.max(current - 1, 0) * size, sessions.size());
        int to = (int) Math.min(from + size, sessions.size());
        return Result.ok(new PageResult<>(sessions.subList(from, to), sessions.size(), current, size));
    }

    @GetMapping(value = "/export", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String userName,
                                         @RequestParam(required = false) String sessionId) {
        List<AiChatLog> logs = groupedSessions(userName, sessionId);
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append("时间,用户名称,会话ID,记录,命中知识ID,IP\n");
        for (AiChatLog log : logs) {
            csv.append(csv(log.getCreateTime() == null ? "" : TIME_FORMATTER.format(log.getCreateTime()))).append(',')
                    .append(csv(log.getUserName())).append(',')
                    .append(csv(log.getSessionId())).append(',')
                    .append(csv(log.getRecordJson())).append(',')
                    .append(csv(log.getMatchedItemIds())).append(',')
                    .append(csv(log.getIp())).append('\n');
        }
        byte[] body = csv.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("ai-chat-logs.csv", StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(body);
    }

    private String csv(Object value) {
        String text = value == null ? "" : String.valueOf(value);
        return "\"" + text.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\"";
    }

    private List<AiChatLog> groupedSessions(String userName, String sessionId) {
        List<AiChatLog> logs = aiChatLogService.list(buildQuery(userName, sessionId).last("LIMIT 10000"));
        enrichUserNames(logs);
        Map<String, List<AiChatLog>> grouped = logs.stream()
                .collect(Collectors.groupingBy(this::sessionKey, LinkedHashMap::new, Collectors.toList()));
        List<AiChatLog> sessions = new ArrayList<>();
        for (List<AiChatLog> group : grouped.values()) {
            AiChatLog latest = group.get(0);
            AiChatLog session = new AiChatLog();
            session.setId(latest.getId());
            session.setCreateTime(latest.getCreateTime());
            session.setUpdateTime(latest.getUpdateTime());
            session.setSessionId(latest.getSessionId());
            session.setUserId(latest.getUserId());
            session.setUserName(latest.getUserName());
            session.setIp(latest.getIp());
            session.setQuestion(latest.getQuestion());
            session.setAnswer(latest.getAnswer());
            session.setMatchedItemIds(mergeMatchedItemIds(group));
            session.setRecordJson(sessionRecordJson(group));
            sessions.add(session);
        }
        return sessions;
    }

    private LambdaQueryWrapper<AiChatLog> buildQuery(String userName, String sessionId) {
        LambdaQueryWrapper<AiChatLog> query = Wrappers.<AiChatLog>lambdaQuery()
                .eq(StringUtils.hasText(sessionId), AiChatLog::getSessionId, sessionId);
        if (StringUtils.hasText(userName)) {
            String value = userName.trim();
            if ("游客".equals(value)) {
                query.isNull(AiChatLog::getUserId);
            } else {
                List<Long> userIds = userService.list(Wrappers.<User>lambdaQuery()
                                .like(User::getUsername, value)
                                .or()
                                .like(User::getNickname, value))
                        .stream()
                        .map(User::getId)
                        .toList();
                query.in(!userIds.isEmpty(), AiChatLog::getUserId, userIds)
                        .eq(userIds.isEmpty(), AiChatLog::getUserId, -1L);
            }
        }
        return query.orderByDesc(AiChatLog::getCreateTime);
    }

    private void enrichUserNames(List<AiChatLog> logs) {
        List<Long> userIds = logs.stream()
                .map(AiChatLog::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, User> users = userIds.isEmpty()
                ? Map.of()
                : userService.listByIds(userIds).stream().collect(Collectors.toMap(User::getId, user -> user));
        for (AiChatLog log : logs) {
            User user = log.getUserId() == null ? null : users.get(log.getUserId());
            log.setUserName(user == null ? "游客" : displayName(user));
        }
    }

    private String sessionKey(AiChatLog log) {
        return StringUtils.hasText(log.getSessionId()) ? log.getSessionId() : "log-" + log.getId();
    }

    private String mergeMatchedItemIds(List<AiChatLog> logs) {
        return logs.stream()
                .map(AiChatLog::getMatchedItemIds)
                .filter(StringUtils::hasText)
                .flatMap(value -> List.of(value.split(",")).stream())
                .map(String::trim)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.joining(","));
    }

    private String displayName(User user) {
        if (StringUtils.hasText(user.getNickname())) {
            return user.getNickname();
        }
        return user.getUsername();
    }

    private String sessionRecordJson(List<AiChatLog> logs) {
        try {
            List<Map<String, String>> records = logs.stream()
                    .sorted((left, right) -> left.getCreateTime().compareTo(right.getCreateTime()))
                    .map(log -> Map.of(
                            "time", log.getCreateTime() == null ? "" : TIME_FORMATTER.format(log.getCreateTime()),
                            "question", log.getQuestion() == null ? "" : log.getQuestion(),
                            "answer", log.getAnswer() == null ? "" : log.getAnswer()
                    ))
                    .toList();
            return objectMapper.writeValueAsString(records);
        } catch (Exception ignored) {
            return "[]";
        }
    }
}
