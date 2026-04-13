package com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckInResponse {
    private Long checkInId;
    private Long taskId;
    private String actionTitle;
    private String actionKind;
    private String aiFeedback;
    private Integer currentStreak;
    private Long distanceEarned;
    private BigDecimal goalCompletionRate;
}