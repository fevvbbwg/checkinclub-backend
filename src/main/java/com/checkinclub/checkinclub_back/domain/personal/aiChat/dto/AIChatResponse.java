package com.checkinclub.checkinclub_back.domain.personal.aiChat.dto;


import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AIChatResponse {
    private Long sessionId;
    private ChatMessageDto userMessage;
    private ChatMessageDto aiMessage;
}