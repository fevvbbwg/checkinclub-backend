//package com.checkinclub.checkinclub_back.domain.goal.dto.response;
//
//import com.checkinclub.checkinclub_back.domain.goal.entity.Goal;
//import com.checkinclub.checkinclub_back.domain.goal.enums.GoalStatus;
//import com.checkinclub.checkinclub_back.domain.goal.enums.GoalType;
//import lombok.Builder;
//import lombok.Data;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.Map;
//
//@Data
//@Builder
//public class GoalResponse {
//    private Long id;
//    private Long userId;
//    private GoalType goalType;
//    private String title;
//    private String description;
//    private String raceCourse;
//    private GoalStatus status;
//    private Boolean isAiGenerated;
//    private BigDecimal completionRate;
//    private Map<String, Object> typeSpecificData;
//    private LocalDate targetDate;
//    private LocalDateTime createdAt;
//
//    public static GoalResponse from(Goal goal) {
//        return GoalResponse.builder()
//                .id(goal.getId())
//                .userId(goal.getUser().getId())
//                .goalType(goal.getGoalType())
//                .title(goal.getTitle())
//                .description(goal.getDescription())
//                .raceCourse(goal.getRaceCourse())
//                .status(goal.getStatus())
//                .isAiGenerated(goal.getIsAiGenerated())
//                .completionRate(goal.getCompletionRate())
//                .typeSpecificData(goal.getTypeSpecificData())
//                .targetDate(goal.getTargetDate())
//                .createdAt(goal.getCreatedAt())
//                .build();
//    }
//}
package com.checkinclub.checkinclub_back.domain.personal.goal.dto.response;

import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class GoalResponse {
    private Long goalId;
    private Long userId;
    private GoalType goalType;
    private String title;
    private String description;
    private String raceCourse;
    private GoalStatus status;
    private Boolean isAiGenerated;
    private BigDecimal completionRate;
    private Map<String, Object> typeSpecificData;
    private LocalDate targetDate;
    private LocalDateTime createdAt;
    private long daysRemaining;
    private String progressMessage;

    public static GoalResponse from(Goal goal) {
        return GoalResponse.builder()
                .goalId(goal.getId())
                .userId(goal.getUser().getId())
                .goalType(goal.getGoalType())
                .title(goal.getTitle())
                .description(goal.getDescription())
                .raceCourse(goal.getRaceCourse())
                .status(goal.getStatus())
                .isAiGenerated(goal.getIsAiGenerated())
                .completionRate(goal.getCompletionRate())
                .typeSpecificData(goal.getTypeSpecificData())
                .targetDate(goal.getTargetDate())
                .createdAt(goal.getCreatedAt())
                .daysRemaining(goal.getDaysRemaining())
                .progressMessage(goal.getProgressMessage())
                .build();
    }
}