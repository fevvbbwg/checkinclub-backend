package com.checkinclub.checkinclub_back.domain.social.crew.service;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import com.checkinclub.checkinclub_back.domain.personal.user.repository.UserRepository;
import com.checkinclub.checkinclub_back.domain.social.CrewMember.entity.CrewMember;
import com.checkinclub.checkinclub_back.domain.social.CrewMember.enums.MemberRole;
import com.checkinclub.checkinclub_back.domain.social.CrewMember.repository.CrewMemberRepository;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.request.CrewCreateRequest;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.request.CrewInviteCreateRequest;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.request.CrewJoinByInviteRequest;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewCreateResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewInviteResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewJoinResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewLeaveResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import com.checkinclub.checkinclub_back.domain.social.crewInvite.entity.CrewInvite;
import com.checkinclub.checkinclub_back.domain.social.crewInvite.enums.InviteStatus;
import com.checkinclub.checkinclub_back.domain.social.crewInvite.repository.CrewInviteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class CrewCommandService {

    private final CrewRepository crewRepository;
    private final CrewMemberRepository crewMemberRepository;
    private final CrewInviteRepository crewInviteRepository;
    private final UserRepository userRepository;

    public CrewCreateResponse createCrew(Long userId, CrewCreateRequest request) {
        User creator = getUser(userId);

        Crew crew = crewRepository.save(Crew.builder()
                .creator(creator)
                .crewType(request.getCrewType())
                .name(request.getName())
                .description(request.getDescription())
                .trackTheme(request.getTrackTheme())
                .isPublic(Boolean.TRUE.equals(request.getIsPublic()))
                .maxMembers(request.getMaxMembers() != null ? request.getMaxMembers() : 50)
                .currentMembersCount(1)
                .build());

        crewMemberRepository.save(CrewMember.builder()
                .workspace(crew)
                .user(creator)
                .role(MemberRole.LEADER)
                .build());

        CrewInvite invite = createInviteEntity(crew, creator, 7);

        return CrewCreateResponse.builder()
                .crewId(crew.getId())
                .name(crew.getName())
                .inviteCode(invite.getInviteCode())
                .inviteExpiresAt(invite.getExpiresAt())
                .build();
    }

    public CrewInviteResponse createInvite(Long userId, Long crewId, CrewInviteCreateRequest request) {
        Crew crew = getCrew(crewId);
        User inviter = getUser(userId);

        validateLeader(crew.getId(), inviter.getId());

        int expiresInDays = request.getExpiresInDays() != null ? request.getExpiresInDays() : 7;
        CrewInvite invite = createInviteEntity(crew, inviter, expiresInDays);

        return CrewInviteResponse.builder()
                .inviteCode(invite.getInviteCode())
                .expiresAt(invite.getExpiresAt())
                .build();
    }

    public CrewJoinResponse joinByInvite(Long userId, CrewJoinByInviteRequest request) {
        User user = getUser(userId);
        CrewInvite invite = crewInviteRepository.findByInviteCode(request.getInviteCode())
                .orElseThrow(() -> new RuntimeException("초대 코드를 찾을 수 없습니다."));

        if (!invite.isValid()) {
            throw new RuntimeException("사용할 수 없는 초대 코드입니다.");
        }

        Crew crew = invite.getCrew();
        if (crewMemberRepository.existsByWorkspaceIdAndUserId(crew.getId(), userId)) {
            throw new RuntimeException("이미 가입한 크루입니다.");
        }
        if (crew.isFull()) {
            throw new RuntimeException("크루 정원이 가득 찼습니다.");
        }

        CrewMember member = crewMemberRepository.save(CrewMember.builder()
                .workspace(crew)
                .user(user)
                .role(MemberRole.RACER)
                .build());

        crew.incrementMemberCount();
        invite.setStatus(InviteStatus.ACCEPTED);

        return CrewJoinResponse.builder()
                .crewId(crew.getId())
                .crewName(crew.getName())
                .memberId(member.getId())
                .role(member.getRole())
                .build();
    }

    public CrewLeaveResponse leaveCrew(Long userId, Long crewId) {
        CrewMember member = crewMemberRepository.findByWorkspaceIdAndUserId(crewId, userId)
                .orElseThrow(() -> new RuntimeException("가입한 크루가 아닙니다."));

        if (member.isLeader()) {
            long leaderCount = crewMemberRepository.countByWorkspaceIdAndRole(crewId, MemberRole.LEADER);
            if (leaderCount <= 1) {
                throw new RuntimeException("마지막 리더는 위임 후 탈퇴할 수 있습니다.");
            }
        }

        Crew crew = member.getWorkspace();
        crewMemberRepository.delete(member);
        crew.decrementMemberCount();

        return new CrewLeaveResponse("크루를 탈퇴했습니다.");
    }

    private CrewInvite createInviteEntity(Crew crew, User inviter, int expiresInDays) {
        CrewInvite invite = CrewInvite.builder()
                .crew(crew)
                .inviter(inviter)
                .expiresAt(LocalDateTime.now().plusDays(expiresInDays))
                .status(InviteStatus.PENDING)
                .build();
        return crewInviteRepository.save(invite);
    }

    private void validateLeader(Long crewId, Long userId) {
        CrewMember member = crewMemberRepository.findByWorkspaceIdAndUserId(crewId, userId)
                .orElseThrow(() -> new RuntimeException("크루 멤버만 초대 코드를 만들 수 있습니다."));
        if (!member.isLeader()) {
            throw new RuntimeException("리더만 초대 코드를 만들 수 있습니다.");
        }
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));
    }

    private Crew getCrew(Long crewId) {
        return crewRepository.findById(crewId)
                .orElseThrow(() -> new RuntimeException("크루를 찾을 수 없습니다."));
    }
}
