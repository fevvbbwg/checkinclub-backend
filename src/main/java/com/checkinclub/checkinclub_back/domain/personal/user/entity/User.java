//package com.checkinclub.checkinclub_back.domain.user.entity;
//
//import com.checkinclub.checkinclub_back.global.common.BaseEntity;
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//
//@Entity
//@Getter @Setter
//@NoArgsConstructor @AllArgsConstructor
//@Builder
//@Table(name="users")
//public class User extends BaseEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "user_id")
//    private Long id;
//
//    @Column(nullable = false, unique = true, length = 50)
//    private String username;
//
//    @Column(nullable = false, unique = true, length = 100)
//    private String email;
//
//    @Column(name = "password_hash", nullable = false)
//    private String passwordHash;
//
//    @Column(name = "profile_image_url" , length =  500)
//    private String profileImageUrl;
//
//    @Column(nullable = false)
//    private String role;
//
//
//    // 레이싱 성과 데이터 ------------------------------------------------------------ 필드들 (주석 지우지 마세유)
//    @Column(name="total")
//    @Builder.Default
//    private Long totalDistance = 0L;
//
//    @Column(name = "vehicle_level")
//    @Builder.Default
//    private Integer vehicleLevel = 1;
//
//    @Column(name = "vehicle_name" , length = 50)
//    private String vehicleName = "starter cart";
//
//    @Column(name ="energy")
//    private Integer energy = 100;
//
//
//    // ㄴ Streak 관리 ( AI 개입에 활용될 필드들 ) 주석 지우지마쇼!!!
//    @Column(name = "current_streak")
//    @Builder.Default
//    private Integer currentStreak = 0;
//
//    @Column(name = "longest_streak")
//    private Integer longestStreak = 0;
//
//    @Column(name = "consecutive_failures")
//    @Builder.Default
//    private Integer consecutiveFailures = 0; // <- AI 개입할 때 필요함. 3 이상이면 AI 개입하게 처리 예정(주석 지우지 마세유)
//
//
//    // ㄴ AI 감독관 관련 데이터 ------------------------------------- 지우지마유
//    @Column(name = "recovery_mode")
//    @Builder.Default
//    private Boolean recoveryMode = false;
//
//    @Column(name = "last_ai_intervention_at")
//    private LocalDateTime lastAiInterventionAt;
//
//    @Column(name = "ai_analysis_score", precision = 3, scale = 2)
//    @Builder.Default
//    private BigDecimal aiAnalysisScore = BigDecimal.valueOf(1.00);
//
//    @Column(name = "morning_briefing_time")
//    @Builder.Default
//    private LocalTime morningBriefingTime = LocalTime.of(9, 0);
//
//
//    public void completeRace(Long distance) {
//        this.currentStreak++;
//        if (this.currentStreak > this.longestStreak) {
//            this.longestStreak = this.currentStreak;
//        }
//        this.consecutiveFailures = 0;
//        this.totalDistance += distance;
//        this.energy = Math.min(100, this.energy + 20);
//    }
//
//    public void failRace() {
//        this.currentStreak = 0;
//        this.consecutiveFailures++;
//        this.energy = Math.max(0, this.energy - 10);
//    }
//
//    public boolean needsAIIntervention() {
//        return this.consecutiveFailures >= 3;
//    }
//
//}
package com.checkinclub.checkinclub_back.domain.personal.user.entity;

import com.checkinclub.checkinclub_back.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Table(name="users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "profile_image_url" , length =  500)
    private String profileImageUrl;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String nickname;


    @Column(name = "exp", nullable = false)
    @Builder.Default
    private Integer exp = 0; // 유저가 획득한 누적 경험치

    @Column(name = "vehicle_level", nullable = false)
    @Builder.Default
    private Integer vehicleLevel = 1; // 현재 장착 중인 차량의 레벨 [cite: 9, 15]

    @Column(name = "vehicle_name" , length = 50, nullable = false)
    @Builder.Default
    private String vehicleName = "낡은 장난감 카트"; // 현재 차량 이름 (기존 starter cart -> 명세서 기본값으로 변경) [cite: 9, 19]
    // =======================================================================


    // 레이싱 성과 데이터
    @Column(name="total", nullable = false)
    @Builder.Default
    private Long totalDistance = 0L;

    @Column(name ="energy", nullable = false)
    @Builder.Default
    private Integer energy = 100;

    @Column(length = 20)
    private String phone;


    // Streak 관리
    @Column(name = "current_streak", nullable = false)
    @Builder.Default
    private Integer currentStreak = 0;

    @Column(name = "longest_streak", nullable = false)
    @Builder.Default
    private Integer longestStreak = 0;

    @Column(name = "consecutive_failures", nullable = false)
    @Builder.Default
    private Integer consecutiveFailures = 0;


    // AI 감독관 관련 데이터
    @Column(name = "recovery_mode", nullable = false)
    @Builder.Default
    private Boolean recoveryMode = false;

    @Column(name = "last_ai_intervention_at")
    private LocalDateTime lastAiInterventionAt;

    @Column(name = "ai_analysis_score", precision = 3, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal aiAnalysisScore = BigDecimal.valueOf(1.00);

    @Column(name = "morning_briefing_time", nullable = false)
    @Builder.Default
    private LocalTime morningBriefingTime = LocalTime.of(9, 0);

    @Column(name = "push_token", length = 200)
    private String pushToken;

    public void updatePushToken(String pushToken) {
        this.pushToken = pushToken;
    }


    /**
     * 경험치를 누적 추가합니다.
     */
    public void addExp(int amount) {
        this.exp += amount;
    }

    /**
     * 차량 레벨 및 이름을 업데이트합니다. (레벨업 및 진화 시 사용)
     */
    public void updateVehicleInfo(int level, String name) {
        this.vehicleLevel = level;
        this.vehicleName = name;
    }
    // =======================================================================


    public void completeRace(Long distance) {
        this.currentStreak++;
        if (this.currentStreak > this.longestStreak) {
            this.longestStreak = this.currentStreak;
        }
        this.consecutiveFailures = 0;
        this.totalDistance += distance;
        this.energy = Math.min(100, this.energy + 20);
    }

    public void failRace() {
        this.currentStreak = 0;
        this.consecutiveFailures++;
        this.energy = Math.max(0, this.energy - 10);
    }

    public boolean needsAIIntervention() {
        return this.consecutiveFailures >= 3;
    }
}