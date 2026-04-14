package com.checkinclub.checkinclub_back.domain.social.crew.service;

import com.checkinclub.checkinclub_back.domain.social.crew.dto.response.CrewMyListResponse;
import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import com.checkinclub.checkinclub_back.domain.social.crew.repository.CrewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CrewQueryService {

    private final CrewRepository crewRepository;

    public List<CrewMyListResponse> getMyCrews() {
        List<Crew> realCrews = crewRepository.findAll();

        return realCrews.stream()
                .map(crew -> new CrewMyListResponse(
                        crew.getId(),
                        crew.getName(), //
                        "진행중",
                        crew.getCurrentMembersCount(),
                        crew.getMaxMembers()
                ))
                .collect(Collectors.toList());
    }
    // CrewQueryService.java 파일 내부 getMyCrews() 메서드 아래에 추가

    // 크루 상세 정보 가져오기 (자바 버전)
    public Crew getCrewDetail(Long crewId) {
        return crewRepository.findById(crewId)
                .orElseThrow(() -> new RuntimeException("해당 크루를 찾을 수 없습니다."));
    }
}
