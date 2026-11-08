package com.checkinclub.checkinclub_back.domain.ai.memory.repository;

import com.checkinclub.checkinclub_back.domain.ai.memory.entity.UserMemory;
import com.checkinclub.checkinclub_back.domain.ai.memory.enums.MemorySource;
import com.checkinclub.checkinclub_back.domain.ai.memory.enums.MemoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface UserMemoryRepository extends JpaRepository<UserMemory, Long> {

    List<UserMemory> findByUserIdAndSource(Long userId, MemorySource source);

    List<UserMemory> findByUserIdAndStatusInOrderByConfidenceDesc(Long userId, Collection<MemoryStatus> statuses);
}
