package com.checkinclub.checkinclub_back.domain.personal.profile.service;

import com.checkinclub.checkinclub_back.domain.personal.checkin.repository.CheckInFeedRepository;
import com.checkinclub.checkinclub_back.domain.personal.goal.entity.Goal;
import com.checkinclub.checkinclub_back.domain.personal.goal.enums.GoalStatus;
import com.checkinclub.checkinclub_back.domain.personal.goal.repository.GoalRepository;
import com.checkinclub.checkinclub_back.domain.personal.profile.dto.response.ProfileCrewResponse;
import com.checkinclub.checkinclub_back.domain.personal.profile.dto.response.ProfileMostActiveCrewResponse;
import com.checkinclub.checkinclub_back.domain.personal.profile.dto.response.ProfileResponse;
import com.checkinclub.checkinclub_back.domain.personal.profile.dto.response.ProfileStatItemResponse;
import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.social.CrewMember.entity.CrewMember;
import com.checkinclub.checkinclub_back.domain.social.CrewMember.repository.CrewMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileQueryService {

    private final UserRepository userRepository;
    private final GoalRepository goalRepository;
    private final CheckInFeedRepository checkInFeedRepository;
    private final CrewMemberRepository crewMemberRepository;

    public ProfileResponse getMyProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        List<Goal> goals = goalRepository.findByUserId(userId);
        long completedGoalsCount = goals.stream()
                .filter(goal -> goal.getStatus() == GoalStatus.COMPLETED)
                .count();
        long activeGoalsCount = goals.stream()
                .filter(goal -> goal.getStatus() == GoalStatus.GOAL_ACTIVE)
                .count();

        long completedCheckinsCount = checkInFeedRepository.countByUserId(userId);

        List<ProfileCrewResponse> crews = List.of();
        ProfileMostActiveCrewResponse mostActiveCrew = null;
        try {
            List<CrewMember> crewMembers = crewMemberRepository.findByUserIdOrderByJoinedAtDesc(userId);

            crews = crewMembers.stream()
                    .filter(member -> member.getWorkspace() != null)
                    .map(member -> ProfileCrewResponse.builder()
                            .crewId(member.getWorkspace().getId())
                            .crewName(member.getWorkspace().getName())
                            .role(member.getRole())
                            .currentMembersCount(member.getWorkspace().getCurrentMembersCount())
                            .maxMembers(member.getWorkspace().getMaxMembers())
                            .totalTeamDistance(safeLong(member.getWorkspace().getTotalTeamDistance()))
                            .progress(safeRate(member.getWorkspace().getAverageCompletionRate()) + "%")
                            .build())
                    .toList();

            mostActiveCrew = crewMembers.stream()
                    .filter(member -> member.getWorkspace() != null)
                    .max(Comparator.comparing(member -> safeLong(member.getWorkspace().getTotalTeamDistance())))
                    .map(member -> ProfileMostActiveCrewResponse.builder()
                            .crewId(member.getWorkspace().getId())
                            .crewName(member.getWorkspace().getName())
                            .recentCheckins("최근 체크인 " + member.getWorkspace().getCurrentMembersCount() + "명 참여")
                            .stats(List.of(
                                    new ProfileStatItemResponse(safeRate(member.getWorkspace().getAverageCompletionRate()) + "%", "진행률"),
                                    new ProfileStatItemResponse(String.valueOf(member.getWorkspace().getCurrentMembersCount()), "멤버"),
                                    new ProfileStatItemResponse(String.valueOf(Math.max(member.getMemberRank() == null ? 1 : member.getMemberRank(), 1)), "순위")
                            ))
                            .build())
                    .orElse(null);
        } catch (Exception e) {
            crews = List.of();
            mostActiveCrew = null;
        }

        int streak = safeInt(user.getCurrentStreak());
        long totalDist = safeLong(user.getTotalDistance());
        int vehicleLvl = Math.max(safeInt(user.getVehicleLevel()), 1);

        List<ProfileStatItemResponse> stats = List.of(
                new ProfileStatItemResponse(String.valueOf(streak), "연속 출석"),
                new ProfileStatItemResponse(String.valueOf(completedCheckinsCount), "완료한 체크인"),
                new ProfileStatItemResponse(String.valueOf(activeGoalsCount), "진행 중 목표"),
                new ProfileStatItemResponse(String.valueOf(completedGoalsCount), "완료 목표")
        );

        return ProfileResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .profileImageUrl(user.getProfileImageUrl())
                .userHandle("@" + user.getUsername())
                .vehicleLevel(vehicleLvl)
                .vehicleName(user.getVehicleName())
                .totalDistance(totalDist)
                .currentStreak(streak)
                .longestStreak(safeInt(user.getLongestStreak()))
                .energy(safeInt(user.getEnergy()))
                .currentXp((int) totalDist)
                .maxXp(vehicleLvl * 1000)
                .completedCheckinsCount(completedCheckinsCount)
                .activeGoalsCount(activeGoalsCount)
                .completedGoalsCount(completedGoalsCount)
                .stats(stats)
                .crews(crews)
                .mostActiveCrew(mostActiveCrew)
                .build();
    }

    private static int safeInt(Integer v) {
        return v == null ? 0 : v;
    }

    private static long safeLong(Long v) {
        return v == null ? 0L : v;
    }

    private static int safeRate(java.math.BigDecimal v) {
        return v == null ? 0 : v.intValue();
    }
}
