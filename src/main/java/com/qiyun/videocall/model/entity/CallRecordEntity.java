package com.qiyun.videocall.model.entity;

import com.qiyun.videocall.model.enums.CallStatus;
import com.qiyun.videocall.model.enums.CallType;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日15 15:23
 * @descriptor
 */
@Data
@Entity
@Table(name = "video_call_record")
public class CallRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 会话ID
     */
    @Column(name = "session_id", length = 64, nullable = false)
    private String sessionId;

    /**
     * 主叫ID
     */
    @Column(name = "caller_id", length = 128, nullable = false)
    private String callerId;

    /**
     * 主叫名称
     */
    @Column(name = "caller_name", length = 64)
    private String callerName;

    /**
     * 被叫ID
     */
    @Column(name = "callee_id", length = 128, nullable = false)
    private String calleeId;

    /**
     * 被叫名称
     */
    @Column(name = "callee_name", length = 64)
    private String calleeName;

    /**
     * 呼叫类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "call_type", length = 32, nullable = false)
    private CallType callType;

    /**
     * 呼叫状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CallStatus status;

    /**
     * 呼叫开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * 呼叫结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 呼叫时长（秒）
     */
    @Column(name = "duration_seconds")
    private Integer durationSeconds = 0;

    /**
     * 是否录制
     */
    @Column(name = "is_recorded")
    private Boolean isRecorded = false;

    /**
     * 录制地址
     */
    @Column(name = "recording_url", length = 512)
    private String recordingUrl;

    /**
     * 结束原因
     */
    @Column(name = "end_reason", length = 64)
    private String endReason;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
