package com.travel.vo;

import lombok.Data;

import java.util.List;

@Data
public class ChatResponse {
    private String answer;
    private List<Suggestion> suggestions;

    @Data
    public static class Suggestion {
        private String label;
        private String path;
        public Suggestion() {}
        public Suggestion(String label, String path) { this.label = label; this.path = path; }
    }
}