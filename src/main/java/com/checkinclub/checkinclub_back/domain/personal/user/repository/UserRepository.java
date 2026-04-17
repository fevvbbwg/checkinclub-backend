package com.checkinclub.checkinclub_back.domain.personal.user.repository;

import com.checkinclub.checkinclub_back.domain.personal.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByNicknameAndPhone(String nickname, String phone);
    Optional<User> findByUsernameAndPhone(String username, String phone);
    boolean existsByUsername(String username);

    // AI 개입 대상 조회 쿼리
    List<User> findByConsecutiveFailuresGreaterThanEqual(int failures);
}
