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

    /**
     * 离线
     */
    OFFLINE("离线"),

    /**
     * 在线
     */
    ONLINE("在线"),

    /**
     * 空闲
     */
    IDLE("空闲"),

    /**
     * 呼叫中
     */
    CALLING("呼叫中"),

    /**
     * 响铃中
     */
    RINGING("响铃中"),

    /**
     * 接听中
     */
    ACCEPTING("接听中"),

    /**
     * 发送OfferSDP中
     */
    OFFER_SDP("发送OfferSDP中"),

    /**
     * 接收AnswerSDP中
     */
    ANSWER_SDP("发送AnswerSDP中"),

    /**
     * 连接中
     */
    CONNECTING("连接中"),

    /**
     * 通话中
     */
    IN_CALL("通话中"),

    /**
     * 忙碌
     */
    BUSY("忙碌"),

    /**
     * 离开
     */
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
