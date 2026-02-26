package com.qiyun.videocall.api;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:37
 * @descriptor
 */
public interface VideoCallUserProvider {

    /**
     * 获取当前登录用户ID
     */
    String getCurrentUserId();

    /**
     * 获取用户昵称
     */
    String getUserNickname(String userId);

    /**
     * 获取用户头像URL
     */
    default String getUserAvatar(String userId) {
        return null;
    }

    /**
     * 检查用户是否在线
     */
    boolean isUserOnline(String userId);

    /**
     * 获取用户设备信息
     */
    default String getUserDeviceInfo(String userId) {
        return "Web";
    }

    /**
     * 批量获取用户信息
     */
    default Map<String, Object> getUsersInfo(List<String> userIds) {
        return Collections.emptyMap();
    }

    /**
     * 验证用户是否允许被呼叫
     */
    default boolean canUserBeCalled(String callerId, String calleeId) {
        return true;
    }

    /**
     * 获取用户好友列表（用于显示在线用户）
     */
    default List<String> getUserFriends(String userId) {
        return Collections.emptyList();
    }
}
