package com.qiyun.videocall.model.enums;

import lombok.Getter;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:36
 * @descriptor
 */
@Getter
public enum UserStatus {
    OFFLINE("离线"),
    ONLINE("在线"),
    IDLE("空闲"),
    CALLING("呼叫中"),
    RINGING("响铃中"),
    ACCEPTING("接听中"),
    OFFER_SDP("发送OfferSDP中"),
    ANSWER_SDP("发送AnswerSDP中"),
    CONNECTING("连接中"),
    IN_CALL("通话中"),
    BUSY("忙碌"),
    AWAY("离开");

    private final String description;

    UserStatus(String description) {
        this.description = description;
    }

    public boolean isAvailable() {
        return this == ONLINE || this == IDLE;
    }

    public boolean isInCall() {
        return this == CALLING || this == RINGING || this == IN_CALL || this == OFFER_SDP || this == ANSWER_SDP
                || this == CONNECTING || this == ACCEPTING;
    }
}
