package com.qiyun.videocall.model.dto;

import com.qiyun.videocall.event.MessageType;
import com.qiyun.videocall.model.enums.CallType;
import lombok.Data;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:53
 * @descriptor
 */
@Data
public class CallRequest {

    /**
     * 呼叫方ID
     */
    private String callerId;

    /**
     * 被叫方ID
     */
    private String calleeId;

    /**
     * 通话类型
     */
    private CallType callType;

    /**
     * 消息类型
     */
    private MessageType messageType;
}