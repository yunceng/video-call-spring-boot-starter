package com.qiyun.videocall.repository;

import com.qiyun.videocall.model.entity.UserPresenceEntity;
import com.qiyun.videocall.model.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日12 12:08
 * @descriptor
 */
@Repository
public interface UserPresenceRepository extends JpaRepository<UserPresenceEntity, String> {

    Optional<UserPresenceEntity> findByUserId(String userId);

    List<UserPresenceEntity> findByStatus(UserStatus status);

    List<UserPresenceEntity> findByStatusIn(List<UserStatus> statuses);

    List<UserPresenceEntity> findByLastSeenAfter(LocalDateTime lastSeen);

    @Query("SELECT u.userId FROM UserPresenceEntity u WHERE u.status IN :statuses")
    List<String> findUserIdsByStatusIn(@Param("statuses") List<UserStatus> statuses);

    @Modifying
    @Transactional
    @Query("UPDATE UserPresenceEntity u SET u.status = :status, u.updatedAt = CURRENT_TIMESTAMP, " +
            "u.currentCallId = :callId WHERE u.userId = :userId")
    int updateUserStatus(
            @Param("userId") String userId,
            @Param("status") UserStatus status,
            @Param("callId") String callId);

    @Modifying
    @Transactional
    @Query("UPDATE UserPresenceEntity u SET u.lastSeen = :lastSeen WHERE u.userId = :userId")
    int updateLastSeen(
            @Param("userId") String userId,
            @Param("lastSeen") LocalDateTime lastSeen);

    @Modifying
    @Transactional
    @Query("DELETE FROM UserPresenceEntity u WHERE u.lastSeen < :expireTime")
    int deleteExpiredUsers(@Param("expireTime") LocalDateTime expireTime);
}
