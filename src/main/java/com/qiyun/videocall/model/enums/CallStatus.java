package com.qiyun.videocall.model.enums;

import lombok.Getter;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:35
 * @descriptor
 */
@Getter
public enum CallStatus {
    INITIATED("已发起"),
    ACCEPTED("已接收"),
    REJECTED("已拒绝"),
    RINGING("响铃中"),
    ANSWERED("已接听"),

    CANCELLED("已取消"),
    NO_ANSWER("未接听"),
    ENDED("已结束");

    private final String description;

    CallStatus(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return this == INITIATED || this == RINGING || this == ANSWERED;
    }

    public boolean isEnded() {
        return this == REJECTED || this == CANCELLED || this == NO_ANSWER || this == ENDED;
    }
}