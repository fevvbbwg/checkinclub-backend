package com.checkinclub.checkinclub_back.domain.personal.goal.dto.response;

import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.response.CheckInFeedResponse;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalFeedResponse {
    private Long goalId;
    private String goalTitle;
    private String goalType;
    private Integer completionRate;
    private LocalDate targetDate;
    private Long daysRemaining;
    private String progressMessage;
    private LocalDate startDate;
    private Integer totalFeedCount;
    private Integer currentStreak;

    private List<CheckInFeedResponse> feedItems;
}