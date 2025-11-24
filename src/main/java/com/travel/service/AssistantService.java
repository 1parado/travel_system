package com.travel.service;

import com.travel.vo.ChatResponse;

public interface AssistantService {
    ChatResponse chat(String message, Long userId);
}