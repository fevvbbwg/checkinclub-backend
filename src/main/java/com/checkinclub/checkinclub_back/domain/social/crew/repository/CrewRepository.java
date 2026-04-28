package com.checkinclub.checkinclub_back.domain.social.crew.repository;

import com.checkinclub.checkinclub_back.domain.social.crew.entity.Crew;
import com.checkinclub.checkinclub_back.domain.social.crew.enums.CrewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CrewRepository extends JpaRepository<Crew, Long> {

    List<Crew> findByCreatorIdOrderByCreatedAtDesc(Long creatorId);

    List<Crew> findByStatus(CrewStatus status);

    List<Crew> findAllByOrderByCreatedAtDesc();

    List<Crew> findByTrackThemeOrderByCreatedAtDesc(String trackTheme);
}
