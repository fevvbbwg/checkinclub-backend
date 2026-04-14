package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMyListResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.service.CrewQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew; // Crew 엔티티 임포트
import org.springframework.web.bind.annotation.PathVariable; // @PathVariable 임포트

import java.util.List;

@RestController
@RequestMapping("/api/query/crews")
@RequiredArgsConstructor
public class CrewQueryController {

    private final CrewQueryService crewQueryService;

    @GetMapping("/me")
    public ResponseEntity<List<CrewMyListResponse>> getMyCrews() {
        List<CrewMyListResponse> myCrews = crewQueryService.getMyCrews();
        return ResponseEntity.ok(myCrews);
    }

    @GetMapping("/{crewId}")
    public ResponseEntity<Crew> getCrewDetail(@PathVariable Long crewId) {
        Crew detail = crewQueryService.getCrewDetail(crewId);
        return ResponseEntity.ok(detail);
    }
}
