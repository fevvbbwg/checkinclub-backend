package com.checkinclub.checkinclub_back.domain.personal.dashboard.dto;

import com.checkinclub.checkinclub_back.domain.personal.action.dto.TodayActionDto;
import com.checkinclub.checkinclub_back.domain.personal.goal.dto.response.GoalResponse;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DashboardResponse {

    private Long userId;
    private String username;
    private String nickname;
    private String vehicleName;
    private Integer vehicleLevel;
    private Long totalDistance;
    private Integer currentStreak;
    private Integer energy;
    private List<GoalResponse> activeGoals;
    private List<TodayActionDto> todayActions;
    private Integer todayCompletedCount;
    private Integer todayTotalCount;
}
