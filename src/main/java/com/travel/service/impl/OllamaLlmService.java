package com.travel.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.travel.service.LlmService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class OllamaLlmService implements LlmService {
    @Value("${ollama.baseUrl:http://localhost:11434}")
    private String baseUrl;
    @Value("${ollama.model:qwen:latest}")
    private String model;
    @Value("${ollama.enabled:true}")
    private boolean enabled;

    private final RestTemplate rt = new RestTemplate();

    @Override
    public String chat(String prompt) {
        if (!enabled) return null;
        try {
            String url = baseUrl + "/api/generate";
            Map<String, Object> req = new HashMap<>();
            req.put("model", model);
            req.put("prompt", prompt);
            req.put("stream", false);
            GenerateResp resp = rt.postForObject(url, req, GenerateResp.class);
            if (resp == null) return null;
            return resp.response;
        } catch (Exception e) {
            return null;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class GenerateResp {
        @JsonProperty("response")
        public String response;
    }
}