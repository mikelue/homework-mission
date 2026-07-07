package com.example.demo.repository;

import java.util.List;

import com.example.demo.model.Mission;
import com.example.demo.model.MissionId;
import com.example.demo.projection.MissionProjection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface MissionRepository extends JpaRepository<Mission, MissionId> {

    @Query("""
            SELECT
                m.id.missionType AS missionType,
                m.status AS status,
                m.playingInfo AS playingInfo,
                m.completedAt AS completedAt
            FROM Mission m
            WHERE m.id.userId = :userId
            ORDER BY m.id.missionType
            """)
    List<MissionProjection> findAllProjectedByUserId(@Param("userId") Long userId);

	@Transactional
    @Modifying
    @Query(value = """
            UPDATE missions
            SET refreshed = b'1'
            WHERE user_id = :userId
              AND mission_type = :missionType
              AND status = 'PENDING'
            """, nativeQuery = true)
    int markRefreshedForPendingMission(@Param("userId") Long userId, @Param("missionType") String missionType);

    @Modifying
    @Query(value = """
            UPDATE missions m
            JOIN (
                SELECT COUNT(DISTINCT gl.game_id) AS launched_game_count
                FROM game_launch_record gl
                JOIN users u ON u.id = gl.user_id
                WHERE gl.user_id = :userId
                  AND gl.launched_at >= u.first_login_time
                  AND gl.launched_at <= DATE_ADD(u.first_login_time, INTERVAL 1 MONTH)
            ) c
            SET m.playing_info = JSON_SET(
                    COALESCE(m.playing_info, JSON_OBJECT()),
                    '$.launched_game_count',
                    c.launched_game_count
                ),
                m.refreshed = b'0',
                m.status = CASE
                    WHEN c.launched_game_count >= 3 THEN 'COMPLETED'
                    ELSE m.status
                END,
                m.completed_at = CASE
                    WHEN c.launched_game_count >= 3 AND m.status = 'PENDING' THEN UTC_TIMESTAMP()
                    ELSE m.completed_at
                END
            WHERE m.user_id = :userId
              AND m.mission_type = 'LAUNCH_DIFFERENT_GAMES'
              AND m.status = 'PENDING'
            """, nativeQuery = true)
    int updateLaunchDifferentGamesProgress(
            @Param("userId") Long userId);

    @Modifying
    @Query(value = """
            UPDATE missions m
            JOIN (
                SELECT COUNT(*) AS play_session_count,
                       COALESCE(SUM(gpr.score), 0) AS total_score
                FROM games_play_record gpr
					JOIN game_launch_record glr ON gpr.game_launch_id = glr.id
					JOIN users u ON u.id = glr.user_id
                WHERE glr.user_id = :userId
					AND gpr.created_at >= u.first_login_time
					AND gpr.created_at <= DATE_ADD(u.first_login_time, INTERVAL 1 MONTH)
            ) s
            SET m.playing_info = JSON_SET(
                    COALESCE(m.playing_info, JSON_OBJECT()),
                    '$.play_session_count',
                    s.play_session_count,
                    '$.current_score',
                    s.total_score
                ),
                m.refreshed = b'0',
                m.status = CASE
                    WHEN s.play_session_count >= 3 AND s.total_score >= 1000 THEN 'COMPLETED'
                    ELSE m.status
                END,
                m.completed_at = CASE
                    WHEN s.play_session_count >= 3 AND s.total_score >= 1000 AND m.status = 'PENDING'
                        THEN UTC_TIMESTAMP()
                    ELSE m.completed_at
                END
            WHERE m.user_id = :userId
              AND m.mission_type = 'PLAY_AND_SCORE'
              AND m.status = 'PENDING'
            """, nativeQuery = true)
    int updatePlayAndScoreProgress(@Param("userId") Long userId);

    @Modifying
    @Query(value = """
            UPDATE missions m
            JOIN (
				WITH dedup AS (
				   SELECT login_date
				   FROM user_login_record
				   WHERE user_id = :userId
				),
				numbered AS (
				   SELECT
					   login_date,
					   DATE_SUB(login_date, INTERVAL ROW_NUMBER() OVER (ORDER BY login_date) DAY) AS grp
				   FROM dedup
				),
				streaks AS (
				   SELECT COUNT(*) AS consecutive_days
				   FROM numbered
				   GROUP BY grp
				)
				SELECT COALESCE(MAX(consecutive_days), 0) AS consecutive_days
				FROM streaks
            ) s
            SET m.playing_info = JSON_SET(
                    COALESCE(m.playing_info, JSON_OBJECT()),
                    '$.current_days',
                    s.consecutive_days
                ),
                m.refreshed = b'0',
                m.status = CASE
                    WHEN s.consecutive_days >= 3 THEN 'COMPLETED'
                    ELSE m.status
                END,
                m.completed_at = CASE
                    WHEN s.consecutive_days >= 3 AND m.status = 'PENDING' THEN UTC_TIMESTAMP()
                    ELSE m.completed_at
                END
            WHERE m.user_id = :userId
              AND m.mission_type = 'CONSECUTIVE_LOGIN'
              AND m.status = 'PENDING'
            """, nativeQuery = true)
    int updateConsecutiveLoginProgress(@Param("userId") Long userId);
}
