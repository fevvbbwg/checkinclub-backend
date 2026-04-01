package com.checkinclub.checkinclub_back.domain.personal.goal.dto.request;


import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
public class GoalCreateRequest {

    private Long userId;

    private GoalType goalType;

    private String title;
    private String description;
    private String userContext; // <- 사용자의 상황 컨텍스트 관련 기록용 필드 추가 !!!!
    private String raceCourse;
    private Map<String , Object> typeSpecificData;
    private LocalDate targetDate;
}
