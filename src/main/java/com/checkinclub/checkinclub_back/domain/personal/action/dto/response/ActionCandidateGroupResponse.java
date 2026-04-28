package com.checkinclub.checkinclub_back.domain.personal.action.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ActionCandidateGroupResponse {

    private Long candidateGroupId;
    private Integer setIndex;
    private String theme;
    private String description;
    private List<ActionResponse> actions;
}
