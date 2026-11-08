package com.checkinclub.checkinclub_back.domain.personal.aiChat.dto;


import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class AIChatResponse {
    private Long sessionId;
    private ChatMessageDto userMessage;
    private ChatMessageDto aiMessage;
    // 이번 답변에 쓴 근거
    private List<ChatEvidenceDto> evidence;
}