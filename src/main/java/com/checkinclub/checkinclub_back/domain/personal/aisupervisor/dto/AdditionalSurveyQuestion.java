package com.checkinclub.checkinclub_back.domain.personal.aisupervisor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdditionalSurveyQuestion {
    private String id;
    private String question;
    private List<String> options;
}