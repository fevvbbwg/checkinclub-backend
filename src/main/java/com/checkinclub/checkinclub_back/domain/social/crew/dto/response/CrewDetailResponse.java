package com.checkinclub.checkinclub_back.domain.social.crew.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CrewDetailResponse {

    private Long crewId;
    private String name;
    private String description;
    private String status;
    private String coverImageUrl;
    private List<MemberBrief> members;

    @Getter
    @Builder
    public static class MemberBrief {
        private Long id;
        private String name;
        private int progress;
        @JsonProperty("isMe")
        private boolean isMe;
    }
}
