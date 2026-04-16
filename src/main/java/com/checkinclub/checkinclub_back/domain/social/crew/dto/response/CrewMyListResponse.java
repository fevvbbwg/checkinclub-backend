package com.checkinclub.checkinclub_back.domain.social.crew.dto.response;

import com.checkinclub.checkinclub_back.domain.social.CrewMember.enums.MemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class CrewMyListResponse {
    private Long crewId;
    private String crewName;
    private String progress;
    private int currentMembersCount;
    private int maxMembers;
    private MemberRole role;
    private Boolean isLeader;
    private String coverImageUrl;
}
