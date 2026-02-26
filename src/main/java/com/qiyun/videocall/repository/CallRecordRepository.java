package com.qiyun.videocall.repository;

import com.qiyun.videocall.model.entity.CallRecordEntity;
import com.qiyun.videocall.model.enums.CallStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:53
 * @descriptor
 */
@Repository
public interface CallRecordRepository extends JpaRepository<CallRecordEntity, Long> {

    /**
     * 根据通话ID查找记录
     */
    List<CallRecordEntity> findBySessionId(String sessionId);

    /**
     * 根据呼叫方ID查找记录
     */
    List<CallRecordEntity> findByCallerId(String callerId);

    /**
     * 根据被叫方ID查找记录
     */
    List<CallRecordEntity> findByCalleeId(String calleeId);

    /**
     * 根据用户ID查找记录（无论是呼叫方还是被叫方）
     */
    @Query("SELECT r FROM CallRecordEntity r WHERE r.callerId = :userId OR r.calleeId = :userId")
    List<CallRecordEntity> findByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID分页查找记录
     */
    @Query("SELECT r FROM CallRecordEntity r WHERE r.callerId = :userId OR r.calleeId = :userId")
    Page<CallRecordEntity> findByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 根据状态查找记录
     */
    List<CallRecordEntity> findByStatus(CallStatus status);

    /**
     * 根据通话类型查找记录
     */
    List<CallRecordEntity> findByCallType(String callType);

    /**
     * 查找指定时间段内的通话记录
     */
    List<CallRecordEntity> findByStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查找用户指定时间段内的通话记录
     */
    @Query("SELECT r FROM CallRecordEntity r WHERE (r.callerId = :userId OR r.calleeId = :userId) " +
            "AND r.startTime BETWEEN :startTime AND :endTime")
    List<CallRecordEntity> findByUserIdAndTimeRange(
            @Param("userId") String userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计用户通话次数
     */
    @Query("SELECT COUNT(r) FROM CallRecordEntity r WHERE r.callerId = :userId OR r.calleeId = :userId")
    long countByUserId(@Param("userId") String userId);

    /**
     * 统计用户通话时长
     */
    @Query("SELECT COALESCE(SUM(r.durationSeconds), 0) FROM CallRecordEntity r WHERE r.callerId = :userId OR r.calleeId = :userId")
    long sumDurationByUserId(@Param("userId") String userId);



    /**
     * 查找最近的通话记录
     */
    @Query("SELECT r FROM CallRecordEntity r ORDER BY r.startTime DESC")
    List<CallRecordEntity> findRecentCalls(Pageable pageable);

    /**
     * 查找未完成的通话记录（用于异常恢复）
     */
    @Query("SELECT r FROM CallRecordEntity r WHERE r.status = 'ANSWERED' AND r.endTime IS NULL")
    List<CallRecordEntity> findIncompleteCalls();

    /**
     * 统计通话质量数据
     */
    @Query("SELECT COUNT(r) as totalCalls, " +
            "AVG(r.durationSeconds) as avgDuration, " +
            "SUM(CASE WHEN r.status = 'ENDED' THEN 1 ELSE 0 END) as completedCalls, " +
            "SUM(CASE WHEN r.status = 'REJECTED' THEN 1 ELSE 0 END) as rejectedCalls " +
            "FROM CallRecordEntity r WHERE r.startTime >= :startDate")
    Object[] getCallStatistics(@Param("startDate") LocalDateTime startDate);
}
