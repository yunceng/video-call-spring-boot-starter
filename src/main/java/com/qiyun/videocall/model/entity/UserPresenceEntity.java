package com.qiyun.videocall.model.entity;

import com.qiyun.videocall.model.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:29
 * @descriptor
 */
@Data
@Entity
@Table(name = "video_call_user_presence")
public class UserPresenceEntity {

    @Id
    @Column(name = "user_id", length = 128)
    private String userId;

    /**
     * 用户名称
     */
    @Column(name = "user_name", length = 64)
    private String userName;

    /**
     * 用户状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private UserStatus status = UserStatus.OFFLINE;

    /**
     * 当前会话ID
     */
    @Column(name = "session_id", length = 128)
    private String sessionId;

    /**
     * 设备类型
     */
    @Column(name = "device_type", length = 64)
    private String deviceType;

    /**
     * IP地址
     */
    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    /**
     * 最后一次登录时间
     */
    @Column(name = "last_seen")
    private LocalDateTime lastSeen;

    /**
     * 当前通话ID
     */
    @Column(name = "current_call_id", length = 64)
    private String currentCallId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}