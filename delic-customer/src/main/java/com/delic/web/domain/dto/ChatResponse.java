package com.delic.web.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatResponse {
    private String id;
    private String object;
    private long created;
    private String model;

    // 处理流式响应中的增量内容
    @JsonProperty("choices")
    private List<Choice> choices;

    // 非标准字段，用于提取流式响应中的部分内容
    @Builder.Default
    private String content = "";

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Choice {
        private int index;
        private Delta delta;
        private String finish_reason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Delta {
        private String content;
    }

    // 辅助方法：获取流式响应中的最新内容
    public String getCurrentContent() {
        if (choices != null && !choices.isEmpty() && choices.get(0).getDelta() != null) {
            return choices.get(0).getDelta().getContent();
        }
        return content;
    }
}