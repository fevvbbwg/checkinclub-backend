//package com.checkinclub.checkinclub_back.domain.goal.entity;
//
//import com.checkinclub.checkinclub_back.domain.goal.enums.GoalStatus;
//import com.checkinclub.checkinclub_back.domain.goal.enums.GoalType;
//import com.checkinclub.checkinclub_back.domain.user.entity.User;
//import com.checkinclub.checkinclub_back.global.common.BaseEntity;
//import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.JdbcTypeCode;
//import org.hibernate.annotations.Type;
//import org.hibernate.type.SqlTypes;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//
//
//@Entity
//@Table(name = "goals", indexes = {
//        @Index(name = "idx_user_status", columnList = "user_id, status"),
//        @Index(name = "idx_goal_type", columnList = "goal_type"),
//        @Index(name = "idx_is_ai_generated", columnList = "is_ai_generated")
//})
//@Getter @Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Goal extends BaseEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "goal_id")
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "goal_type", nullable = false)
//    private GoalType goalType;
//
//    @Column(nullable = false, length = 200)
//    private String title;
//
//    @Column(columnDefinition = "TEXT")
//    private String description;
//
//    @Column(name = "race_course", length = 100)
//    private String raceCourse;
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    private GoalStatus status = GoalStatus.ACTIVE;
//
//    @Column(name = "is_ai_generated")
//    @Builder.Default
//    private Boolean isAiGenerated = false;
//
//    @Column(name = "original_goal_id")
//    private Long originalGoalId;
//
//    @Column(name = "completion_rate", precision = 5, scale = 2)
//    @Builder.Default
//    private BigDecimal completionRate = BigDecimal.ZERO;
//
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "type_specific_data", columnDefinition = "jsonb")
//    @Builder.Default
//    private Map<String, Object> typeSpecificData = new HashMap<>();
//
//    @Column(name = "target_date")
//    private LocalDate targetDate;
//
//
//    public void updateCompletionRate(BigDecimal newRate) {
//        if (newRate == null) return;
//
//
//        if (newRate.compareTo(BigDecimal.ZERO) < 0) {
//            this.completionRate = BigDecimal.ZERO;
//        } else if (newRate.compareTo(BigDecimal.valueOf(100)) > 0) {
//            this.completionRate = BigDecimal.valueOf(100);
//        } else {
//            this.completionRate = newRate;
//        }
//
//
//        if (this.completionRate.compareTo(BigDecimal.valueOf(100)) >= 0) {
//            this.status = GoalStatus.COMPLETED;
//        }
//    }
//
//    public boolean isActive() {
//        return GoalStatus.ACTIVE.equals(this.status);
//    }
//
//    public boolean isCompleted() {
//        return GoalStatus.COMPLETED.equals(this.status);
//    }
//}
package com.checkinclub.checkinclub_back.domain.personal.goal.entity;

import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalType;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "goals", indexes = {
        @Index(name = "idx_user_status", columnList = "user_id, status"),
        @Index(name = "idx_goal_type", columnList = "goal_type"),
        @Index(name = "idx_is_ai_generated", columnList = "is_ai_generated")
})
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Goal extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false)
    private GoalType goalType;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "race_course", length = 100)
    private String raceCourse;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private GoalStatus status = GoalStatus.GOAL_ACTIVE;

    @Column(name = "is_ai_generated")
    @Builder.Default
    private Boolean isAiGenerated = false;

    @Column(name = "original_goal_id")
    private Long originalGoalId;

    @Column(name = "completion_rate", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal completionRate = BigDecimal.ZERO;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "type_specific_data", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> typeSpecificData = new HashMap<>();

    @Column(name = "target_date")
    private LocalDate targetDate;

    // --- 명세서 로직 추가 ---
    public long getDaysRemaining() {
        if (this.targetDate == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), this.targetDate);
    }

    public String getProgressMessage() {
        if (this.status == GoalStatus.COMPLETED) return "완주를 축하합니다! 🏁";
        if (this.status == GoalStatus.DELETED) return "중단된 레이스입니다.";
        double rate = this.completionRate.doubleValue();
        if (rate >= 80) return "피니시 라인이 보입니다! 마지막 스퍼트! 🔥";
        if (rate >= 50) return "절반의 고개를 넘었습니다. 계속 달려요! 🏃‍♂️";
        return "순조로운 레이스입니다. 체크인을 잊지 마세요! 🏎️";
    }

    public void softDelete() {
        this.status = GoalStatus.DELETED;
    }

    public void updateCompletionRate(BigDecimal newRate) {
        if (newRate == null) return;
        if (newRate.compareTo(BigDecimal.ZERO) < 0) this.completionRate = BigDecimal.ZERO;
        else if (newRate.compareTo(BigDecimal.valueOf(100)) > 0) this.completionRate = BigDecimal.valueOf(100);
        else this.completionRate = newRate;

        if (this.completionRate.compareTo(BigDecimal.valueOf(100)) >= 0) {
            this.status = GoalStatus.COMPLETED;
        }
    }
}