package com.checkinclub.checkinclub_back.domain.social.feed.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class CheckInFeedResponse {

    private Long checkInId;
    private Long userId;
    private String username;
    private String nickname;
    private String profileImageUrl;
    private String vehicleName;
    private Long goalId;
    private String goalTitle;
    private Long actionId;
    private String actionTitle;
    private String note;
    private String proofImageUrl;
    private String aiFeedback;
    private String status;
    private Long distanceEarned;
    private LocalDate checkinDate;
}
