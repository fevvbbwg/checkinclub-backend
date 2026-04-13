package com.checkinclub.checkinclub_back.domain.personal.goal.dto;

import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.DailyCheckinTask;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalDayTaskItemDto {
    private Long taskId;
    private Long actionId;
    private String title;
    private String description;
    private String actionKind;
    private String verificationMethod;
    private String status;

    public static GoalDayTaskItemDto from(DailyCheckinTask task) {
        return GoalDayTaskItemDto.builder()
                .taskId(task.getId())
                .actionId(task.getAction() != null ? task.getAction().getId() : null)
                .title(task.getTitle())
                .description(task.getDescription())
                .actionKind(task.getActionKind() != null ? task.getActionKind().name() : null)
                .verificationMethod(task.getVerificationMethod() != null ? task.getVerificationMethod() : null)
                .status(task.getStatus() != null ? task.getStatus().name() : null)
                .build();
    }
}