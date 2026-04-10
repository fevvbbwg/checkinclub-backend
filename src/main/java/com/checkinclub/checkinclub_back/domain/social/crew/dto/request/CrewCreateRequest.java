package com.checkinclub.checkinclub_back.domain.social.crew.dto.request;

import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrewCreateRequest {

    @NotBlank
    private String name;

    @NotNull
    private CrewType crewType;

    private String description;

    private String trackTheme;

    private Boolean isPublic;

    @Min(2)
    @Max(100)
    private Integer maxMembers;
}
