package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.GameLaunchRecord;

public interface GameLaunchRecordRepository extends JpaRepository<GameLaunchRecord, Long> {

    boolean existsByUserIdAndGameId(Long userId, Long gameId);

    Optional<GameLaunchRecord> findByUserIdAndGameId(Long userId, Long gameId);

    long countByUserId(Long userId);

    @Modifying
    @Query(value = """
            UPDATE game_launch_record
            SET total_score = total_score + :score
            WHERE id = :id
            """, nativeQuery = true)
    int addTotalScoreById(@Param("id") Long id, @Param("score") int score);
}
