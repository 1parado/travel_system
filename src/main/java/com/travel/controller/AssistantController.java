package com.travel.controller;

import com.travel.dto.ChatRequest;
import com.travel.service.AssistantService;
import com.travel.utils.Result;
import com.travel.vo.ChatResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {
    private final AssistantService assistantService;
    public AssistantController(AssistantService assistantService) { this.assistantService = assistantService; }

    @PostMapping("/chat")
    public Result<ChatResponse> chat(@Valid @RequestBody ChatRequest req) {
        Long uid = currentUserIdOrNull();
        ChatResponse r = assistantService.chat(req.getMessage(), uid);
        return Result.ok(r);
    }

    private Long currentUserIdOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        return null;
    }
}