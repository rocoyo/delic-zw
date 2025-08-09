package com.delic.web.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    private String model;
    private List<Message> messages;
    private boolean stream = true;
    private String assistant_id;
    private String user_id;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Message {
        private String role = "user";
        private List<Content> content;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private String type = "text";
        private String text;

        public Content(String text) {
            this.text = text;
        }
    }
}
