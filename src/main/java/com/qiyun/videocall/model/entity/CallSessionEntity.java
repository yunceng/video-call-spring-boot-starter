package com.qiyun.videocall.model.entity;

import com.qiyun.videocall.model.enums.CallStatus;
import com.qiyun.videocall.model.enums.CallType;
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
@Table(name = "video_call_session")
public class CallSessionEntity {

    @Id
    @Column(name = "id", length = 64)
    private String id;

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
    @Column(name = "callee_name", length = 255)
    private String calleeName;

    /**
     * 通话类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "call_type", length = 32, nullable = false)
    private CallType callType = CallType.VIDEO;

    /**
     * 通话状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private CallStatus status = CallStatus.INITIATED;

    /**
     * 呼叫SDP
     */
    @Column(name = "offer_sdp", columnDefinition = "TEXT")
    private String offerSdp;

    /**
     * 回复SDP
     */
    @Column(name = "answer_sdp", columnDefinition = "TEXT")
    private String answerSdp;

    /**
     * 通话开始时间
     */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /**
     * 通话接听时间
     */
    @Column(name = "answer_time")
    private LocalDateTime answerTime;

    /**
     * 通话结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 通话时长
     */
    @Column(name = "duration_seconds")
    private Integer durationSeconds = 0;

    /**
     * 录音文件URL
     */
    @Column(name = "recording_url", length = 512)
    private String recordingUrl;

    /**
     * 元数据
     */
    @Column(name = "metadata", columnDefinition = "jsonb")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}