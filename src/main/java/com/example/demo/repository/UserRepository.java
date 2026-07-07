package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.example.demo.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByAccount(String account);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findWithLockById(Long id);

    @Modifying
    @Query(value = """
            UPDATE users
            SET first_login_time = UTC_TIMESTAMP()
            WHERE id = :userId
              AND first_login_time IS NULL
            """, nativeQuery = true)
    int updateFirstLoginTimeIfNull(@Param("userId") Long userId);

    @Modifying
    @Query(value = """
            UPDATE users u
            SET u.total_reward = u.total_reward + 777,
                u.mission_completed = b'1'
            WHERE u.id = :userId
              AND u.mission_completed = b'0'
              AND (
                    SELECT COUNT(*)
                    FROM missions m
                    WHERE m.user_id = u.id
                      AND m.status = 'COMPLETED'
              ) >= 3
            """, nativeQuery = true)
    int rewardIfAllMissionsCompleted(@Param("userId") Long userId);
}
