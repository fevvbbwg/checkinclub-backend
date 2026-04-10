package com.checkinclub.checkinclub_back.domain.personal.aiChat.repository;

import com.checkinclub.checkinclub_back.domain.personal.aiChat.entity.AIChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AIChatMessageRepository extends JpaRepository<AIChatMessage, Long> {
    List<AIChatMessage> findTop10BySessionIdOrderByCreatedAtAsc(Long sessionId);

    List<AIChatMessage> findBySessionIdOrderByCreatedAtAsc(Long id);
}