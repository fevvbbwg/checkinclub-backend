package com.checkinclub.checkinclub_back.domain.social.feed.repository;

import com.checkinclub.checkinclub_back.domain.social.feed.entity.Feed;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedRepository extends JpaRepository<Feed, Long> {
    Page<Feed> findByCrewId(Long crewId, Pageable pageable);
    List<Feed> findByUserId(Long userId);
}