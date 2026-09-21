package com.checkinclub.checkinclub_back.domain.personal.goal.dto.response;

import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class AdminGoalResponse {
    private Long id;
    private String title;
    private String raceCourse;
    private String goalType;
    private String username;
    private String nickname;
    private BigDecimal completionRate;
    private String status;
    private Boolean isAiGenerated;
    private LocalDate startDate;
    private LocalDate targetDate;

    public static AdminGoalResponse from(Goal goal) {
        if (goal == null) return null;

        return AdminGoalResponse.builder()
                .id(goal.getId())
                .title(goal.getTitle() != null ? goal.getTitle() : "")
                .raceCourse(goal.getRaceCourse() != null ? goal.getRaceCourse() : "")
                .goalType(goal.getGoalType() != null ? goal.getGoalType().toString() : "일반")
                .username(goal.getUser() != null ? goal.getUser().getUsername() : "알수없음")
                .nickname(goal.getUser() != null ? goal.getUser().getNickname() : "알수없음")
                .completionRate(goal.getCompletionRate() != null ? goal.getCompletionRate() : BigDecimal.ZERO)
                .status(goal.getStatus() != null ? goal.getStatus().toString() : "GOAL_ACTIVE")
                .isAiGenerated(goal.getIsAiGenerated() != null ? goal.getIsAiGenerated() : false)
                .startDate(goal.getStartDate())
                .targetDate(goal.getTargetDate())
                .build();
    }
}