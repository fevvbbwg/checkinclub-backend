package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMemberResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMyListResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.service.CrewQueryService;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/query/crews")
@RequiredArgsConstructor
public class CrewQueryController {

    private final CrewQueryService crewQueryService;

    @GetMapping("/created/me")
    public ResponseEntity<List<CrewMyListResponse>> getMyCreatedCrews() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CrewMyListResponse> createdCrews = crewQueryService.getCreatedCrews(userId);
        return ResponseEntity.ok(createdCrews);
    }

    @GetMapping("/me")
    public ResponseEntity<List<CrewMyListResponse>> getMyCrews() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CrewMyListResponse> myCrews = crewQueryService.getMyCrews(userId);
        return ResponseEntity.ok(myCrews);
    }

    @GetMapping("/joined/me")
    public ResponseEntity<List<CrewMyListResponse>> getMyJoinedCrews() {
        Long userId = SecurityUtil.getCurrentUserId();
        List<CrewMyListResponse> myCrews = crewQueryService.getMyCrews(userId);
        return ResponseEntity.ok(myCrews);
    }

    @GetMapping("/{crewId}")
    public ResponseEntity<Crew> getCrewDetail(@PathVariable Long crewId) {
        Crew detail = crewQueryService.getCrewDetail(crewId);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<CrewMyListResponse>> getAllCrews() {
        List<CrewMyListResponse> crews = crewQueryService.getAllCrews();
        return ResponseEntity.ok(crews);
    }

    @GetMapping("/{crewId}/members")
    public ResponseEntity<List<CrewMemberResponse>> getCrewMembers(@PathVariable Long crewId) {
        return ResponseEntity.ok(crewQueryService.getCrewMembers(crewId));
    }
}
