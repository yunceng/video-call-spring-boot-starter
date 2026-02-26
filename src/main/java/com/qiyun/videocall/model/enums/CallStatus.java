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
    /**
     * 已发起
     */
    INITIATED("已发起"),

    /**
     * 已接收
     */
    ACCEPTED("已接收"),

    /**
     * 已拒绝
     */
    REJECTED("已拒绝"),

    /**
     * 响铃中
     */
    RINGING("响铃中"),

    /**
     * 已接听
     */
    ANSWERED("已接听"),

    /**
     * 已取消
     */
    CANCELLED("已取消"),

    /**
     * 未接听
     */
    NO_ANSWER("未接听"),

    /**
     * 已结束
     */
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