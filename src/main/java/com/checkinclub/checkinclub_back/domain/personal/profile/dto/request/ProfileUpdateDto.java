package com.checkinclub.checkinclub_back.domain.personal.profile.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateDto {
    private String userHandle;
    private String vehicleName;
}