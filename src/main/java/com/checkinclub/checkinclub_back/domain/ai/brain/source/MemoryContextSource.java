package com.checkinclub.checkinclub_back.domain.ai.brain.source;

import com.checkinclub.checkinclub_back.domain.ai.brain.ContextLayer;
import com.checkinclub.checkinclub_back.domain.ai.brain.ContextSource;
import com.checkinclub.checkinclub_back.domain.ai.brain.ContextTopic;
import com.checkinclub.checkinclub_back.domain.ai.brain.EvidenceLine;
import com.checkinclub.checkinclub_back.domain.ai.memory.entity.UserMemory;
import com.checkinclub.checkinclub_back.domain.ai.memory.enums.MemoryKind;
import com.checkinclub.checkinclub_back.domain.ai.memory.enums.MemoryStatus;
import com.checkinclub.checkinclub_back.domain.ai.memory.repository.UserMemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** ③ 알아낸 사실 — 답변에 쓸 수 있는 것만 */
@Component
@RequiredArgsConstructor
public class MemoryContextSource implements ContextSource {

    private final UserMemoryRepository memoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EvidenceLine> collect(Long userId, LocalDate today) {
        return memoryRepository.findByUserIdAndStatusInOrderByConfidenceDesc(userId, List.of(MemoryStatus.ACTIVE))
                .stream()
                .filter(m -> m.getConfidence() >= UserMemory.ACTIVE_THRESHOLD)
                .map(m -> new EvidenceLine(m.getStatement(), ContextLayer.FACT, topicOf(m.getKind()),
                        m.getConfidence(), m.getLastSeen(), m.getId()))
                .toList();
    }

    static ContextTopic topicOf(MemoryKind kind) {
        return switch (kind) {
            case TIME_PREFERENCE -> ContextTopic.TIME_PATTERN;
            case WEEKDAY_PATTERN -> ContextTopic.WEEKDAY;
            case MOMENTUM, COMPLETION_RATE -> ContextTopic.MOMENTUM;
            case TASK_TYPE -> ContextTopic.TASK_TYPE;
        };
    }
}
