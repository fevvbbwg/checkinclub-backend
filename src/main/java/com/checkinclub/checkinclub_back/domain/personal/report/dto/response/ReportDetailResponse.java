package com.checkinclub.checkinclub_back.domain.personal.report.dto.response;

import com.checkinclub.checkinclub_back.domain.personal.report.entity.PersonalReport;
import com.checkinclub.checkinclub_back.domain.personal.report.entity.ReportContent;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReportDetailResponse {

    private ReportSummaryResponse summary;
    private ReportContent content;

    public static ReportDetailResponse from(PersonalReport r) {
        return ReportDetailResponse.builder()
                .summary(ReportSummaryResponse.from(r))
                .content(r.getContent())
                .build();
    }
}
