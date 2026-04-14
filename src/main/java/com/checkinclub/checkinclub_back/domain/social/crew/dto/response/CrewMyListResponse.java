package com.checkinclub.checkinclub_back.domain.social.crew.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CrewMyListResponse {
    private Long crewId;
    private String crewName;
    private String progress;
    private int currentMembersCount;
    private int maxMembers;
}
