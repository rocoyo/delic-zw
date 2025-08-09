package com.delic.web.service.stream;

import com.delic.config.AiConfig;
import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.dto.ChatRequest;
import com.delic.web.domain.dto.ChatResponse;
import com.delic.web.domain.entity.ChatMessage;
import com.delic.web.domain.entity.ChatSession;
import com.delic.web.mapper.ChatMessageMapper;
import com.delic.web.mapper.ChatSessionMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import reactor.util.retry.Retry;

import java.io.IOException;
import java.time.Duration;
import java.util.Date;
import java.util.Objects;

@Service
public class AiService {
    private final WebClient webClient;
    private final AiConfig config;
    private final ChatSessionMapper chatSessionMapper;
    private final ChatMessageMapper chatMessageMapper;


    public AiService(AiConfig config, ChatSessionMapper chatSessionMapper, ChatMessageMapper chatMessageMapper) {
        this.config = config;
        this.chatSessionMapper = chatSessionMapper;
        this.chatMessageMapper = chatMessageMapper;

        // 配置连接池
        ConnectionProvider provider = ConnectionProvider.builder("doubao-ai-pool")
                .maxConnections(100)
                .pendingAcquireTimeout(Duration.ofSeconds(30))
                .build();

        // 配置HTTP客户端
        HttpClient httpClient = HttpClient.create(provider)
                .responseTimeout(Duration.ofMillis(config.getReadTimeout()));
//                .connectTimeout(Duration.ofMillis(config.getConnectionTimeout()));

        this.webClient = WebClient.builder()
                .baseUrl(config.getApiUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader("Authorization", "Bearer " + config.getApiKey())
                .defaultHeader("X-Source", "'X-Source: openapi")
                .build();
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 创建新会话并保存问题
    public Long startNewSession(Long sessionId, Long userId, String question) {

        ChatSession session = new ChatSession();
        if (sessionId == null) {
            // 创建会话
            session.setCustomerId(userId);
            session.setFirstQuestion(question);

            // 截取前10个字符作为会话名称
            String sessionName = question.length() > 10
                    ? question.substring(0, 10) + "..."
                    : question;
            session.setSessionName(sessionName);

            // 保存会话
            int res = chatSessionMapper.insertChatSession(session);
            sessionId = session.getId();
        }
        // 保存问题消息
        saveMessage(sessionId, "QUESTION", question);

        return sessionId;
    }

    // 保存消息
    public int saveMessage(Long sessionId, String type, String content) {
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setMessageType(type);
        message.setContent(content);
        message.setCreateTime(new Date());

        if (Objects.equals(type, "ANSWER")) {
            message.setResponseTime(new Date());
        }

        return chatMessageMapper.insertChatMessage(message);
    }

    public Flux<ChatResponse> streamChatResponse(ChatRequest request, Long sessionId, boolean needSave) {
        if (request == null) {
            return Flux.error(new IllegalArgumentException("请求参数不能为空"));
        }
        StringBuilder fullAnswer = new StringBuilder();

        // 设置用户ID和助手ID
        request.setAssistant_id(config.getAutoId());
        request.setUser_id("club-" + CustomerSecurityUtils.getUserId());

        return webClient.post()
                .uri("/openapi/v1/agent/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), response ->
                        Mono.error(new ResponseStatusException(response.statusCode(), "客户端请求错误")))
                .onStatus(status -> status.is5xxServerError(), response ->
                        Mono.error(new ResponseStatusException(response.statusCode(), "服务端响应错误")))
                .bodyToFlux(String.class) // 接收原始字符串流
                .flatMap(chunk -> {
                    // 处理SSE格式的数据行
                    if (chunk == null || chunk.trim().isEmpty() || chunk.startsWith(":") || chunk.equals("[DONE]")) {
                        return Flux.empty();
                    }
                    // 提取data: 前缀后的数据
                    String data = chunk.startsWith("data: ") ? chunk.substring(6) : chunk;

                    try {
                        // 尝试解析为ChatResponse
                        ChatResponse response = objectMapper.readValue(data, ChatResponse.class);
                        return Flux.just(response);
                    } catch (Exception e) {
                        // 解析失败，可能是部分数据，尝试提取content字段
                        try {
                            // 提取增量内容
                            String content = extractContentFromChunk(data);
                            if (content != null && !content.isEmpty()) {
                                ChatResponse partialResponse = new ChatResponse();
                                partialResponse.setContent(content); // 假设ChatResponse有setContent方法
                                return Flux.just(partialResponse);
                            }
                        } catch (Exception ex) {
                            // 忽略无法解析的块
                            System.err.println("无法解析的响应块: " + chunk);
                        }
                        return Flux.empty();
                    }
                })
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .filter(e -> e instanceof IOException || e instanceof WebClientException)
                        .doBeforeRetry(retrySignal -> {
                            System.err.println("重试请求: " + retrySignal.failure().getMessage());
                        }))
                .doOnSubscribe(s -> System.out.println("开始流式响应"))
                .doOnComplete(() -> System.out.println("流式响应完成"))
                .doOnError(e -> System.err.println("流式响应错误: " + e.getMessage()))
                .doOnNext(response -> {
                    // 提取当前内容
                    String content = response.getCurrentContent();
                    if (content != null && needSave) {
                        fullAnswer.append(content);
                    }
                }).doOnComplete(() -> {
                    // 流结束后保存完整回答
                    if (fullAnswer.length() > 0 && needSave) {
                        saveMessage(sessionId, "ANSWER", fullAnswer.toString());
                    }
                });
    }

    private String extractContentFromChunk(String data) {
        // 简单的JSON解析，提取content字段
        try {
            int contentStart = data.indexOf("\"content\":\"") + 11;
            if (contentStart > 11) {
                int contentEnd = data.indexOf("\"", contentStart);
                if (contentEnd > contentStart) {
                    return data.substring(contentStart, contentEnd);
                }
            }
        } catch (Exception e) {
            // 忽略解析错误
        }
        return null;
    }
}
