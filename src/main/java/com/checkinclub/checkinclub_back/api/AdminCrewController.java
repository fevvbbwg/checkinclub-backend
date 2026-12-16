package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewSummaryResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.service.CrewCommandService;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewDetailResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMemberResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.service.CrewQueryService;
import com.checkinclub.checkinclub_back.domain.social.crewNotice.dto.response.CrewNoticeResponse;
import com.checkinclub.checkinclub_back.domain.social.crewNotice.service.CrewNoticeService;
import com.checkinclub.checkinclub_back.global.security.SecurityUtil;
import com.checkinclub.checkinclub_back.domain.adminconsole.service.AdminActionAuditService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin Crew", description = "관리자 전용 크루 관리 API")
@RestController
@RequestMapping("/api/admin/crews")
@RequiredArgsConstructor
public class AdminCrewController {

    private final CrewCommandService crewCommandService;
    private final CrewQueryService crewQueryService;
    private final CrewNoticeService crewNoticeService;
    private final AdminActionAuditService audit;

    @Operation(summary = "전체 크루 목록 조회 (관리자용 페이징/검색)")
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ADMIN_READ_ONLY')")
    public ResponseEntity<ApiResponse<Page<CrewSummaryResponse>>> getAllCrewsForAdmin(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Page<CrewSummaryResponse> response = crewCommandService.getAdminCrewList(search, pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "관리자 크루 목록 조회 성공"));
    }

    @GetMapping("/{crewId}/details")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ADMIN_READ_ONLY')")
    public ResponseEntity<ApiResponse<CrewDetailResponse>> getCrewDetails(@PathVariable Long crewId) {
        return ResponseEntity.ok(ApiResponse.success(crewQueryService.getCrewDetailResponse(crewId, SecurityUtil.getCurrentUserId()), "크루 상세 조회 성공"));
    }

    @GetMapping("/{crewId}/members")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ADMIN_READ_ONLY')")
    public ResponseEntity<ApiResponse<List<CrewMemberResponse>>> getCrewMembers(@PathVariable Long crewId) {
        return ResponseEntity.ok(ApiResponse.success(crewQueryService.getCrewMembers(crewId), "크루 회원 조회 성공"));
    }

    @GetMapping("/{crewId}/notices")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_ADMIN_READ_ONLY')")
    public ResponseEntity<ApiResponse<List<CrewNoticeResponse>>> getCrewNotices(@PathVariable Long crewId) {
        return ResponseEntity.ok(ApiResponse.success(crewNoticeService.getNoticesForAdmin(crewId), "크루 공지 조회 성공"));
    }

    @Operation(summary = "크루 강제 폐쇄/삭제")
    @DeleteMapping("/{crewId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCrewByAdmin(@PathVariable Long crewId) {
        crewCommandService.deleteCrewByAdmin(crewId);
        audit.record("크루 삭제", "CREW", crewId);
        return ResponseEntity.ok(ApiResponse.success(null, "크루가 성공적으로 삭제되었습니다."));
    }
}
