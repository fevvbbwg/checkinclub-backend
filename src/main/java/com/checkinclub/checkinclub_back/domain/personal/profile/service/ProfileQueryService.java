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
        List<CrewMember> crewMembers = crewMemberRepository.findByUserIdOrderByJoinedAtDesc(userId);

        List<ProfileCrewResponse> crews = crewMembers.stream()
                .map(member -> ProfileCrewResponse.builder()
                        .crewId(member.getWorkspace().getId())
                        .crewName(member.getWorkspace().getName())
                        .role(member.getRole())
                        .currentMembersCount(member.getWorkspace().getCurrentMembersCount())
                        .maxMembers(member.getWorkspace().getMaxMembers())
                        .totalTeamDistance(member.getWorkspace().getTotalTeamDistance())
                        .progress(member.getWorkspace().getAverageCompletionRate().intValue() + "%")
                        .build())
                .toList();

        ProfileMostActiveCrewResponse mostActiveCrew = crewMembers.stream()
                .max(Comparator.comparing(member -> member.getWorkspace().getTotalTeamDistance()))
                .map(member -> ProfileMostActiveCrewResponse.builder()
                        .crewId(member.getWorkspace().getId())
                        .crewName(member.getWorkspace().getName())
                        .recentCheckins("최근 체크인 " + member.getWorkspace().getCurrentMembersCount() + "명 참여")
                        .stats(List.of(
                                new ProfileStatItemResponse(member.getWorkspace().getAverageCompletionRate().intValue() + "%", "진행률"),
                                new ProfileStatItemResponse(String.valueOf(member.getWorkspace().getCurrentMembersCount()), "멤버"),
                                new ProfileStatItemResponse(String.valueOf(Math.max(member.getMemberRank(), 1)), "순위")
                        ))
                        .build())
                .orElse(null);

        List<ProfileStatItemResponse> stats = List.of(
                new ProfileStatItemResponse(String.valueOf(user.getCurrentStreak()), "연속 출석"),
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
                .vehicleLevel(user.getVehicleLevel())
                .vehicleName(user.getVehicleName())
                .totalDistance(user.getTotalDistance())
                .currentStreak(user.getCurrentStreak())
                .longestStreak(user.getLongestStreak())
                .energy(user.getEnergy())
                .currentXp(Math.toIntExact(user.getTotalDistance()))
                .maxXp(user.getVehicleLevel() * 1000)
                .completedCheckinsCount(completedCheckinsCount)
                .activeGoalsCount(activeGoalsCount)
                .completedGoalsCount(completedGoalsCount)
                .stats(stats)
                .crews(crews)
                .mostActiveCrew(mostActiveCrew)
                .build();
    }
}
