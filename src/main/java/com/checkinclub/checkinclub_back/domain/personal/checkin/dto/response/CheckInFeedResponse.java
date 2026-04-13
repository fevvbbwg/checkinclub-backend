package com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response;

import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CheckInFeedResponse {

    private Long checkInId;
    private Long taskId;
    private Long actionId;
    private Long goalId;

    private String goalTitle;
    private String actionTitle;
    private String actionKind;

    private LocalDate checkinDate;
    private LocalDateTime checkinTime;

    private String note;
    private String proofImageUrl;
    private String aiFeedback;
    private String status;
    private BigDecimal valueReported;
    private Long distanceEarned;

    public static CheckInFeedResponse from(CheckIn checkIn) {
        return CheckInFeedResponse.builder()
                .checkInId(checkIn.getId())
                .taskId(checkIn.getTask() != null ? checkIn.getTask().getId() : null)
                .actionId(checkIn.getAction() != null ? checkIn.getAction().getId() : null)
                .goalId(
                        checkIn.getAction() != null && checkIn.getAction().getGoal() != null
                                ? checkIn.getAction().getGoal().getId()
                                : null
                )
                .goalTitle(
                        checkIn.getAction() != null && checkIn.getAction().getGoal() != null
                                ? checkIn.getAction().getGoal().getTitle()
                                : null
                )
                .actionTitle(checkIn.getAction() != null ? checkIn.getAction().getTitle() : null)
                .actionKind(
                        checkIn.getAction() != null && checkIn.getAction().getKind() != null
                                ? checkIn.getAction().getKind().name()
                                : null
                )
                .checkinDate(checkIn.getCheckinDate())
                .checkinTime(checkIn.getCreatedAt() != null
                        ? checkIn.getCreatedAt()
                        : checkIn.getCheckinDate().atStartOfDay())
                .note(checkIn.getNote())
                .proofImageUrl(checkIn.getProofImageUrl())
                .aiFeedback(checkIn.getAiFeedback())
                .status(checkIn.getStatus() != null ? checkIn.getStatus().name() : null)
                .valueReported(checkIn.getValueReported())
                .distanceEarned(checkIn.getDistanceEarned())
                .build();
    }
}