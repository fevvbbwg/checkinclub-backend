package com.checkinclub.checkinclub_back.domain.personal.aisupervisor.dto.response;

import com.checkinclub.checkinclub_back.domain.personal.aisupervisor.entity.AIRecommendation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIRecommendationResponse {

    private Long recommendationId;
    private Long interventionId;

    private String recommendedTitle;
    private String recommendedDescription;
    private String recommendedRecurrenceRule;
    private String aiReasoning;
    private BigDecimal expectedSuccessRate;
    private String status;
    private String analysisContent;
    private String triggerReason;
    private Long originalGoalId;
    private Long originalActionId;
    private Long createdActionId;

    private LocalDateTime createdAt;

    public static AIRecommendationResponse from(AIRecommendation rec) {
        return AIRecommendationResponse.builder()
                .recommendationId(rec.getId())
                .interventionId(rec.getIntervention().getId())
                .recommendedTitle(rec.getRecommendedTitle())
                .recommendedDescription(rec.getRecommendedDescription())
                .recommendedRecurrenceRule(rec.getRecommendedRecurrenceRule())
                .aiReasoning(rec.getAiReasoning())
                .expectedSuccessRate(rec.getExpectedSuccessRate())
                .createdActionId(rec.getCreatedActionId())
                .status(rec.getStatus())
                .analysisContent(
                        rec.getIntervention() != null
                                ? rec.getIntervention().getAnalysisContent()
                                : null
                )
                .triggerReason(
                        rec.getIntervention() != null
                                ? rec.getIntervention().getTriggerReason()
                                : null
                )
                .originalGoalId(rec.getOriginalGoalId())
                .originalActionId(rec.getOriginalActionId())
                .createdAt(rec.getCreatedAt())
                .build();
    }
}