package com.qiyun.videocall.service;

import com.qiyun.videocall.model.dto.OnlineUser;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.model.vo.UserPresenceStatisticsVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:52
 * @descriptor
 */
public interface UserPresenceService {


    /**
     * 更新用户状态
     *
     * @param userId
     * @param status
     * @param callId
     */
    void updateUserStatus(String userId, UserStatus status, String callId);

    /**
     * 获取用户状态
     *
     * @param userId
     * @return
     */
    UserStatus getUserStatus(String userId);

    /**
     * 判断用户是否在线
     *
     * @param userId
     * @return
     */
    boolean isUserAvailable(String userId);

    /**
     * 获取所有在线用户
     *
     * @return
     */
    List<OnlineUser> getOnlineUsers();

    /**
     * 获取用户的好友在线状态
     *
     * @param userId
     * @return
     */
    List<OnlineUser> getFriendOnlineStatus(String userId);

    /**
     * 更新用户活动时间
     *
     * @param userId
     */
    void updateUserActivity(String userId, Long heartbeatTime);

    /**
     * 获取用户最后活动时间
     *
     * @param userId
     * @return
     */
    LocalDateTime getUserLastSeen(String userId);

    /**
     * 清理过期用户
     */
    void cleanupExpiredUsers();

    /**
     * 获取用户统计信息
     *
     * @return
     */
    UserPresenceStatisticsVO getUserStatistics();

    /**
     * 设置用户是否离开
     *
     * @param userId
     * @param isAway
     */
    void setUserAway(String userId, boolean isAway);

    /**
     * 设置用户是否繁忙
     *
     * @param userId
     * @param isBusy
     * @param reason
     */
    void setUserBusy(String userId, boolean isBusy, String reason);

    /**
     * 批量更新用户状态
     *
     * @param userIds
     * @param status
     */
    void batchUpdateUserStatus(List<String> userIds, UserStatus status);
}
