package com.qiyun.videocall.event;

import com.qiyun.videocall.model.dto.VideoCallSocketMessage;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日13 13:36
 * @descriptor
 */
public enum MessageType {

    /**
     * 心跳消息
     */
    PING("ping", Object.class),

    /**
     * 发起通话消息
     */
    CALL("CALL", VideoCallSocketMessage.CallSession.class),

    /**
     * 发起通话结果消息
     */
    CALL_RESULT("CALL_RESULT", VideoCallSocketMessage.CallResult.class),

    /**
     * 接受通话消息
     */
    ACCEPT("ACCEPT", VideoCallSocketMessage.CallSession.class),

    /**
     * 拒绝通话消息
     */
    REJECT("REJECT", VideoCallSocketMessage.CallSession.class),

    /**
     * 呼叫SDP消息
     */
    OFFER("OFFER", VideoCallSocketMessage.Offer.class),

    /**
     * 回复SDP消息
     */
    ANSWER("ANSWER", VideoCallSocketMessage.Answer.class),

    /**
     * ICE消息
     */
    ICE_CANDIDATE("ICE_CANDIDATE", VideoCallSocketMessage.IceCandidate.class),

    /**
     * 挂断通话消息
     */
    HANGUP("HANGUP", VideoCallSocketMessage.CallSession.class),

    /**
     * 取消通话消息
     */
    CANCEL("CANCEL", VideoCallSocketMessage.CallSession.class),

    /**
     * 通话超时消息
     */
    TIMEOUT("TIMEOUT", VideoCallSocketMessage.CallSession.class),

    /**
     * 用户状态变化消息
     */
    USER_STATUS_CHANGE("USER_STATUS_CHANGE", VideoCallSocketMessage.UserInfo.class),

    /**
     * 心跳消息
     */
    HEARTBEAT("HEARTBEAT", VideoCallSocketMessage.HeartbeatMessage.class),

    /**
     * 订阅Topic消息
     */
    SUBSCRIBE("SUBSCRIBE", VideoCallSocketMessage.SubscribeChangeTopicMessage.class),

    /**
     * 取消订阅Topic消息
     */
    UNSUBSCRIBE("UNSUBSCRIBE", VideoCallSocketMessage.SubscribeChangeTopicMessage.class),

    /**
     * 未知消息
     */
    UNKNOWN("unknown", Void.class),
    ;

    private final String type;

    private final Class<?> clazz;

    MessageType(String type, Class<?> clazz) {
        this.type = type;
        this.clazz = clazz;
    }

    public String getType() {
        return type;
    }

    public Class<?> getClazz() {
        return clazz;
    }

    public static MessageType getByType(String type) {
        for (MessageType value : values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
