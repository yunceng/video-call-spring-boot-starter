package com.qiyun.videocall.api;

import com.qiyun.videocall.model.enums.UserStatus;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:44
 * @descriptor 用户状态变化监听器
 */
public interface UserStatusListener {

    /**
     * 用户状态变化
     * @param userId
     * @param oldStatus
     * @param newStatus
     */
    default void onUserStatusChanged(String userId, UserStatus oldStatus, UserStatus newStatus){
        // 默认实现，可以在此处发送状态变化通知
    }

    /**
     * 用户上线
     * @param userId
     * @param sessionId
     */
    default void onUserOnline(String userId, String sessionId) {
        // 可以在此处发送上线通知
    }

    /**
     * 用户下线
     * @param userId
     * @param sessionId
     */
    default void onUserOffline(String userId, String sessionId) {
        // 可以在此处清理用户资源
    }
}