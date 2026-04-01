package com.checkinclub.checkinclub_back.domain.personal.user.repository;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository  extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);

    // AI 개입용 쿼리 -- 지우지 마라유
    List<User> findByConsecutiveFailuresGreaterThanEqual(int failures);
}
