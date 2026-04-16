package com.checkinclub.checkinclub_back.domain.social.crew.service;

import com.checkinclub.checkinclub_back.domain.social.CrewMember.entity.CrewMember;
import com.checkinclub.checkinclub_back.domain.social.CrewMember.repository.CrewMemberRepository;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMemberResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMyListResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CrewQueryService {

    private final CrewRepository crewRepository;
    private final CrewMemberRepository crewMemberRepository;

    public List<CrewMyListResponse> getCreatedCrews(Long userId) {
        return crewRepository.findByCreatorIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toMyListResponse)
                .collect(Collectors.toList());
    }

    public List<CrewMyListResponse> getMyCrews(Long userId) {
        return crewMemberRepository.findByUserIdOrderByJoinedAtDesc(userId).stream()
                .map(this::toMyListResponse)
                .collect(Collectors.toList());
    }

    public Crew getCrewDetail(Long crewId) {
        return crewRepository.findById(crewId)
                .orElseThrow(() -> new RuntimeException("해당 크루를 찾을 수 없습니다."));
    }

    private CrewMyListResponse toMyListResponse(Crew crew) {
        return CrewMyListResponse.builder()
                .crewId(crew.getId())
                .crewName(crew.getName())
                .progress("진행중")
                .currentMembersCount(crew.getCurrentMembersCount())
                .maxMembers(crew.getMaxMembers())
                .coverImageUrl(crew.getCoverImageUrl())
                .build();
    }

    private CrewMyListResponse toMyListResponse(CrewMember member) {
        Crew crew = member.getWorkspace();
        return CrewMyListResponse.builder()
                .crewId(crew.getId())
                .crewName(crew.getName())
                .progress("진행중")
                .currentMembersCount(crew.getCurrentMembersCount())
                .maxMembers(crew.getMaxMembers())
                .role(member.getRole())
                .isLeader(member.isLeader())
                .coverImageUrl(crew.getCoverImageUrl())
                .build();
    }

    public List<CrewMyListResponse> getAllCrews() {
        return crewRepository.findAll().stream()
                .map(crew -> CrewMyListResponse.builder()
                        .crewId(crew.getId())
                        .crewName(crew.getName())
                        .progress("진행중")
                        .currentMembersCount(0)
                        .maxMembers(crew.getMaxMembers())
                        .coverImageUrl(crew.getCoverImageUrl())
                        .build())
                .toList();
    }

    public List<CrewMemberResponse> getCrewMembers(Long crewId) {
        return crewMemberRepository.findByWorkspaceIdOrderByJoinedAtAsc(crewId).stream()
                .map(CrewMemberResponse::from)
                .collect(Collectors.toList());
    }
}
