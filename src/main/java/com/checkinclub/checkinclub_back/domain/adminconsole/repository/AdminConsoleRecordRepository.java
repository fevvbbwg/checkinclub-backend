package com.checkinclub.checkinclub_back.domain.adminconsole.repository;

import com.checkinclub.checkinclub_back.domain.adminconsole.entity.AdminConsoleRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AdminConsoleRecordRepository extends JpaRepository<AdminConsoleRecord, Long>, JpaSpecificationExecutor<AdminConsoleRecord> {
    long countByRecordType(String recordType);
    long countByRecordTypeAndStatusNot(String recordType, String status);
    long countByRecordTypeAndStatusIn(String recordType, List<String> statuses);

    @Query("""
            SELECT r.createdAt AS createdAt, r.status AS status, r.title AS title, r.relatedId AS relatedId
            FROM AdminConsoleRecord r
            WHERE r.recordType = :recordType
              AND r.createdAt >= :fromInclusive
              AND r.createdAt < :toExclusive
            ORDER BY r.createdAt
            """)
    List<AdminStatsRecordRow> findStatsRows(
            @Param("recordType") String recordType,
            @Param("fromInclusive") LocalDateTime fromInclusive,
            @Param("toExclusive") LocalDateTime toExclusive);

    interface AdminStatsRecordRow {
        LocalDateTime getCreatedAt();
        String getStatus();
        String getTitle();
        Long getRelatedId();
    }
}
