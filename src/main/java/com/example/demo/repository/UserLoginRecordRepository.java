package com.example.demo.repository;

import com.example.demo.model.UserLoginRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.Instant;
import java.util.Optional;

public interface UserLoginRecordRepository extends JpaRepository<UserLoginRecord, Long> {

    Optional<UserLoginRecord> findByUserIdAndLoginDate(Long userId, LocalDate loginDate);

    @Modifying
    @Query(
            value = """
                    INSERT INTO user_login_record (user_id, login_date, logged_in_at)
                    VALUES (:userId, :loginDate, :loginDateTime)
                    ON DUPLICATE KEY UPDATE
                        logged_in_at = :loginDateTime
                    """,
            nativeQuery = true)
    void upsertLoginRecord(
            @Param("userId") Long userId,
            @Param("loginDateTime") Instant loginDateTime,
            @Param("loginDate") LocalDate loginDate);
}
