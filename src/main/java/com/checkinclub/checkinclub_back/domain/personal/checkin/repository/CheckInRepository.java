package com.checkinclub.checkinclub_back.domain.personal.checkin.repository;

import com.checkinclub.checkinclub_back.domain.personal.checkin.entity.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    Optional<CheckIn> findByActionIdAndCheckinDate(Long actionId , LocalDate date);

    List<CheckIn> findByUserIdAndCheckinDate(Long userId , LocalDate date);

    List<CheckIn> findByActionId(Long actionId);

    List<CheckIn> findByActionIdOrderByCheckinDateDesc(Long actionId);

    List<CheckIn> findByUserIdAndCheckinDateBetween(
            Long userId, LocalDate startDate, LocalDate endDate
    );

    List<CheckIn> findByUserIdAndCheckinDateBetweenOrderByCheckinDateAsc(
            Long userId, LocalDate startDate, LocalDate endDate
    );

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, String status);

    long countByUserIdAndIsLate(Long userId, boolean isLate);
}
