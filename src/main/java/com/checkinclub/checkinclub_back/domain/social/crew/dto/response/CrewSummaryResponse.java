package com.checkinclub.checkinclub_back.domain.social.crew.dto.response;

import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CrewSummaryResponse {

    private Long crewId;
    private String name;
    private CrewType crewType;
    private String description;
    private String trackTheme;
    private Boolean isPublic;
    private Integer maxMembers;
    private Integer currentMembersCount;
    private String coverImageUrl;

    public static CrewSummaryResponse from(Crew crew) {
        return CrewSummaryResponse.builder()
                .crewId(crew.getId())
                .name(crew.getName())
                .crewType(crew.getCrewType())
                .description(crew.getDescription())
                .trackTheme(crew.getTrackTheme())
                .isPublic(crew.getIsPublic())
                .maxMembers(crew.getMaxMembers())
                .currentMembersCount(crew.getCurrentMembersCount())
                .coverImageUrl(crew.getCoverImageUrl())
                .build();
    }
}
