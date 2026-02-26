package com.qiyun.videocall.event;

import com.qiyun.videocall.model.dto.VideoCallSocketMessage;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日13 13:36
 * @descriptor
 */
public enum MessageType {

    PING("ping", Object.class),

    CALL("CALL", VideoCallSocketMessage.CallSession.class),

    CALL_RESULT("CALL_RESULT", VideoCallSocketMessage.CallResult.class),

    ACCEPT("ACCEPT", VideoCallSocketMessage.CallSession.class),

    REJECT("REJECT", VideoCallSocketMessage.CallSession.class),

    OFFER("OFFER", VideoCallSocketMessage.Offer.class),

    ANSWER("ANSWER", VideoCallSocketMessage.Answer.class),

    ICE_CANDIDATE("ICE_CANDIDATE", VideoCallSocketMessage.IceCandidate.class),

    HANGUP("HANGUP", VideoCallSocketMessage.CallSession.class),

    CANCEL("CANCEL", VideoCallSocketMessage.CallSession.class),

    TIMEOUT("TIMEOUT", VideoCallSocketMessage.CallSession.class),

    USER_STATUS_CHANGE("USER_STATUS_CHANGE", VideoCallSocketMessage.UserInfo.class),

    HEARTBEAT("HEARTBEAT", VideoCallSocketMessage.HeartbeatMessage.class),

    SUBSCRIBE("SUBSCRIBE", VideoCallSocketMessage.SubscribeChangeTopicMessage.class),

    UNSUBSCRIBE("UNSUBSCRIBE", VideoCallSocketMessage.SubscribeChangeTopicMessage.class),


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
