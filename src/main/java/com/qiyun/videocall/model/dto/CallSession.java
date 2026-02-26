package com.qiyun.videocall.model.dto;

import com.qiyun.videocall.model.enums.CallStatus;
import com.qiyun.videocall.model.enums.CallType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:58
 * @descriptor
 */
@Data
public class CallSession {

    /**
     * 通话会话ID
     */
    private String id;

    /**
     * 呼叫方ID
     */
    private String callerId;

    /**
     * 呼叫方名称
     */
    private String callerName;

    /**
     * 被叫方ID
     */
    private String calleeId;

    /**
     * 被叫方名称
     */
    private String calleeName;

    /**
     * 通话类型
     */
    private CallType callType;

    /**
     * 通话状态
     */
    private CallStatus status;

    /**
     * 通话开始时间
     */
    private LocalDateTime startTime;

    /**
     * 接听时间
     */
    private LocalDateTime answerTime;

    /**
     * 通话结束时间
     */
    private LocalDateTime endTime;

    /**
     * 通话时长（秒）
     */
    private Integer durationSeconds = 0;

    /**
     * Offer SDP
     */
    private String offerSdp;

    /**
     * Answer SDP
     */
    private String answerSdp;

    /**
     * 通话时长（秒）
     */
    private Integer duration;

    /**
     * 是否录制
     *
     **/
    private Boolean recorded;

    /**
     * 录制文件URL
     */
    private String recordingUrl;
}
