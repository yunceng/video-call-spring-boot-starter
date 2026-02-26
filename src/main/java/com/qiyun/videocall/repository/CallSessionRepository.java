package com.qiyun.videocall.repository;

import com.qiyun.videocall.model.entity.CallSessionEntity;
import com.qiyun.videocall.model.enums.CallStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:53
 * @descriptor
 */
@Repository
public interface CallSessionRepository extends JpaRepository<CallSessionEntity, String> {

    Optional<CallSessionEntity> findByIdAndStatus(String id, CallStatus status);

    List<CallSessionEntity> findByCallerIdOrCalleeId(String callerId, String calleeId);

    List<CallSessionEntity> findByStatusInAndStartTimeBefore(Collection<CallStatus> status, LocalDateTime startTime);

    @Query("SELECT c FROM CallSessionEntity c WHERE (c.callerId = :userId OR c.calleeId = :userId) " +
            "AND c.status IN :statuses ORDER BY c.startTime DESC")
    List<CallSessionEntity> findByUserIdAndStatusIn(
            @Param("userId") String userId,
            @Param("statuses") List<CallStatus> statuses);

    @Query("SELECT c FROM CallSessionEntity c WHERE c.status IN :statuses ORDER BY c.startTime DESC")
    List<CallSessionEntity> findByStatusIn(@Param("statuses") List<CallStatus> statuses);

    @Query("SELECT COUNT(c) FROM CallSessionEntity c WHERE c.callerId = :userId " +
            "AND c.status = :status AND c.startTime >= :startTime")
    long countByCallerIdAndStatusSince(
            @Param("userId") String userId,
            @Param("status") CallStatus status,
            @Param("startTime") LocalDateTime startTime);

    @Modifying
    @Transactional
    @Query("UPDATE CallSessionEntity c SET c.status = :newStatus, c.endTime = :endTime, " +
            "c.durationSeconds = :duration WHERE c.id = :id AND c.status = :oldStatus")
    int updateCallStatus(
            @Param("id") String id,
            @Param("oldStatus") CallStatus oldStatus,
            @Param("newStatus") CallStatus newStatus,
            @Param("endTime") LocalDateTime endTime,
            @Param("duration") Integer duration);

    @Query(value = "SELECT * FROM video_call_session c WHERE (c.caller_id = :userId OR c.callee_id = :userId) AND c.status IN ('INITIATED', 'RINGING', 'ANSWERED') ORDER BY c.start_time DESC LIMIT 1", nativeQuery = true)
    Optional<CallSessionEntity> findCurrentCallByUserId(@Param("userId") String userId);
}
