package com.delic.web.controller.stream;

import com.delic.utils.CustomerSecurityUtils;
import com.delic.web.domain.dto.ChatRequest;
import com.delic.web.domain.dto.ChatResponse;
import com.delic.web.service.stream.AiService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/stream")
public class ChatController {

    private final AiService aiService;

    public ChatController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping(path = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatResponse> chat(@RequestBody ChatRequest request, @RequestParam(required = false) Long sessionId) {
        // 确保启用流式响应
        request.setStream(true);
        sessionId = aiService.startNewSession(sessionId,
                CustomerSecurityUtils.getUserId(),
                request.getMessages().get(0).getContent().get(0).getText());
        Flux<ChatResponse> responseFlux = aiService.streamChatResponse(request, sessionId, true);

        return responseFlux;
    }

    @PostMapping(path = "/chatNoSave", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ChatResponse> chatNoSave(@RequestBody ChatRequest request) {
        // 确保启用流式响应
        request.setStream(true);
        Flux<ChatResponse> responseFlux = aiService.streamChatResponse(request, null, false);
        return responseFlux;
    }


}
