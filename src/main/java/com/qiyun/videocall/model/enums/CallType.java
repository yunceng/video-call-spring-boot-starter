package com.qiyun.videocall.model.enums;

import lombok.Getter;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:36
 * @descriptor
 */
@Getter
public enum CallType {
    VIDEO("视频通话"),
    VOICE("语音通话"),
    SCREEN_SHARE("屏幕共享");

    private final String description;

    CallType(String description) {
        this.description = description;
    }
}
