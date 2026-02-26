package com.qiyun.videocall.service.impl;

import com.google.common.collect.Lists;
import com.qiyun.videocall.api.VideoCallUserProvider;
import com.qiyun.videocall.model.dto.CallSession;
import com.qiyun.videocall.model.dto.OnlineUser;
import com.qiyun.videocall.model.entity.UserPresenceEntity;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.model.vo.UserPresenceStatisticsVO;
import com.qiyun.videocall.repository.UserPresenceRepository;
import com.qiyun.videocall.service.CallSessionService;
import com.qiyun.videocall.service.UserPresenceService;
import com.qiyun.videocall.websocket.WebSocketSessionManagerService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日14 14:51
 * @descriptor
 */
@Slf4j
public class UserPresenceServiceImpl implements UserPresenceService {

    @Resource
    private WebSocketSessionManagerService sessionManager;

    @Resource
    private VideoCallUserProvider userProvider;

    @Resource
    private UserPresenceRepository userPresenceRepository;

    @Resource
    private CallSessionService callSessionService;

    // 内存缓存：用户ID -> 最后活动时间
    private final Map<String, LocalDateTime> userActivityCache = new ConcurrentHashMap<>();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(String userId, UserStatus status, String callId) {
        if(StringUtils.isBlank(userId)){
            return;
        }
        try {
            // 从用户提供者获取用户信息
            String userName = userProvider.getUserNickname(userId);

            // 查找或创建用户在线状态记录
            UserPresenceEntity presence = userPresenceRepository.findByUserId(userId)
                    .orElse(new UserPresenceEntity());

            presence.setUserId(userId);
            presence.setUserName(userName);
            presence.setStatus(status);
            presence.setLastSeen(LocalDateTime.now());
            presence.setCurrentCallId(callId);

            // 如果用户在线，更新会话信息
            if (status != UserStatus.OFFLINE) {
                String sessionId = sessionManager.getUserSessionId(userId);
                if (sessionId != null) {
                    presence.setSessionId(sessionId);
                }
            } else {
                presence.setSessionId(null);
                presence.setCurrentCallId(null);
            }

            // 保存到数据库
            userPresenceRepository.save(presence);

            // 更新活动缓存
            userActivityCache.put(userId, LocalDateTime.now());

            log.debug("更新用户状态成功: userId={}, status={}, callId={}", userId, status, callId);

        } catch (Exception e) {
            log.error("更新用户状态失败: userId={}, status={}", userId, status, e);
        }
    }

    /**
     * 获取用户状态
     */
    @Override
    public UserStatus getUserStatus(String userId) {
        try {
            // 首先检查用户是否在WebSocket会话中
            boolean isOnlineInSession = sessionManager.isUserOnline(userId);

            if (isOnlineInSession) {
                // 检查数据库中的状态
                return userPresenceRepository.findByUserId(userId)
                        .map(UserPresenceEntity::getStatus)
                        .orElse(UserStatus.ONLINE);
            } else {
                // 用户不在WebSocket会话中，标记为离线
                return UserStatus.OFFLINE;
            }
        } catch (Exception e) {
            log.error("获取用户状态失败: userId={}", userId, e);
            return UserStatus.OFFLINE;
        }
    }

    /**
     * 检查用户是否可用（空闲）
     */
    @Override
    public boolean isUserAvailable(String userId) {
        UserStatus status = getUserStatus(userId);
        return status.isAvailable();
    }

    /**
     * 获取在线用户列表
     */
    @Override
    public List<OnlineUser> getOnlineUsers() {
        List<UserStatus> userStatuses = new ArrayList<>();
        userStatuses.add(UserStatus.ONLINE);
        userStatuses.add(UserStatus.IDLE);
        userStatuses.add(UserStatus.CALLING);
        userStatuses.add(UserStatus.RINGING);
        userStatuses.add(UserStatus.IN_CALL);
        userStatuses.add(UserStatus.ACCEPTING);
        userStatuses.add(UserStatus.CONNECTING);
        userStatuses.add(UserStatus.OFFER_SDP);
        userStatuses.add(UserStatus.ANSWER_SDP);
        userStatuses.add(UserStatus.AWAY);
        try {
            // 从数据库获取在线用户
            List<UserPresenceEntity> onlineUsers = userPresenceRepository.findByStatusIn(userStatuses);
            return onlineUsers.stream()
                    .map(this::convertToOnlineUser)
                    .sorted(Comparator.comparing(OnlineUser::getUserId))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("获取在线用户列表失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取用户好友在线状态（如果系统支持好友功能）
     */
    @Override
    public List<OnlineUser> getFriendOnlineStatus(String userId) {
        try {
            // 获取用户好友列表
            List<String> friendIds = userProvider.getUserFriends(userId);

            if (friendIds == null || friendIds.isEmpty()) {
                return Collections.emptyList();
            }

            // 批量查询好友状态
            return friendIds.stream()
                    .map(friendId -> {
                        OnlineUser user = new OnlineUser();
                        user.setUserId(friendId);
                        user.setUserName(userProvider.getUserNickname(friendId));
                        user.setStatus(getUserStatus(friendId));
                        user.setLastActive(getUserLastSeen(friendId));
                        return user;
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("获取好友在线状态失败: userId={}", userId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 更新用户最后活动时间
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserActivity(String userId, Long heartbeatTime) {
        if(StringUtils.isBlank(userId)){
            return;
        }
        try {
            // 更新数据库
            Instant instant = Instant.ofEpochMilli(heartbeatTime);
            ZonedDateTime zonedDateTime = instant.atZone(ZoneId.systemDefault()); // 使用系统默认时区
            LocalDateTime heartbeatDateTime = zonedDateTime.toLocalDateTime(); // 转换为LocalDateTime

            userPresenceRepository.updateLastSeen(userId, heartbeatDateTime);

            // 更新缓存
            userActivityCache.put(userId, heartbeatDateTime);

            log.debug("更新用户活动时间: userId={}", userId);

        } catch (Exception e) {
            log.error("更新用户活动时间失败: userId={}", userId, e);
        }
    }

    /**
     * 获取用户最后活动时间
     */
    @Override
    public LocalDateTime getUserLastSeen(String userId) {
        // 首先从缓存获取
        LocalDateTime lastSeen = userActivityCache.get(userId);

        if (lastSeen == null) {
            // 从数据库获取
            lastSeen = userPresenceRepository.findByUserId(userId)
                    .map(UserPresenceEntity::getLastSeen)
                    .orElse(LocalDateTime.now().minusDays(1));

            // 更新缓存
            userActivityCache.put(userId, lastSeen);
        }

        return lastSeen;
    }

    /**
     * 清理过期用户状态（定时任务）
     */
    @Override
    @Scheduled(fixedDelay = 30000) // 每30s执行一次
    public void cleanupExpiredUsers() {
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusSeconds(30);

            // 清理超过30s无活动的用户
            int deletedCount = userPresenceRepository.deleteExpiredUsers(cutoffTime);

            if (deletedCount > 0) {
                log.info("清理过期用户状态: count={}", deletedCount);
            }

            // 清理缓存
            userActivityCache.entrySet().removeIf(entry ->
                    entry.getValue().isBefore(cutoffTime));

        } catch (Exception e) {
            log.error("清理过期用户状态失败", e);
        }
    }

    /**
     * 获取用户数统计
     */
    @Override
    public UserPresenceStatisticsVO getUserStatistics() {
        try {
            // 统计总人数
            long totalUsers = userPresenceRepository.count();

            //统计在线和空闲人数
            long onlineUsers = userPresenceRepository
                    .findByStatusIn(Lists.newArrayList(UserStatus.ONLINE, UserStatus.IDLE))
                    .size();

            //统计通话中人数
            long inCallUsers = userPresenceRepository
                    .findByStatusIn(Lists.newArrayList(UserStatus.IN_CALL, UserStatus.CALLING, UserStatus.RINGING,
                            UserStatus.ACCEPTING, UserStatus.CONNECTING, UserStatus.OFFER_SDP, UserStatus.ANSWER_SDP))
                    .size();

            //统计离开人数
            long awayUsers = userPresenceRepository
                    .findByStatus(UserStatus.AWAY)
                    .size();

            return new UserPresenceStatisticsVO(totalUsers, onlineUsers, inCallUsers, awayUsers, System.currentTimeMillis());
        } catch (Exception e) {
            log.error("获取用户统计失败", e);
            return new UserPresenceStatisticsVO();
        }
    }

    /**
     * 设置用户离开状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setUserAway(String userId, boolean isAway) {
        try {
            UserStatus newStatus = isAway ? UserStatus.AWAY : UserStatus.IDLE;
            updateUserStatus(userId, newStatus, null);

            log.info("设置用户离开状态: userId={}, isAway={}", userId, isAway);

        } catch (Exception e) {
            log.error("设置用户离开状态失败: userId={}, isAway={}", userId, isAway, e);
        }
    }

    /**
     * 设置用户忙碌状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setUserBusy(String userId, boolean isBusy, String reason) {
        try {
            UserStatus newStatus = isBusy ? UserStatus.BUSY : UserStatus.IDLE;
            updateUserStatus(userId, newStatus, null);

            log.info("设置用户忙碌状态: userId={}, isBusy={}, reason={}",
                    userId, isBusy, reason);

        } catch (Exception e) {
            log.error("设置用户忙碌状态失败: userId={}, isBusy={}", userId, isBusy, e);
        }
    }

    /**
     * 批量更新用户状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateUserStatus(List<String> userIds, UserStatus status) {
        try {
            for (String userId : userIds) {
                updateUserStatus(userId, status, null);
            }

            log.info("批量更新用户状态: count={}, status={}", userIds.size(), status);

        } catch (Exception e) {
            log.error("批量更新用户状态失败", e);
        }
    }

    /**
     * 实体转OnlineUser DTO
     *
     * @param entity
     * @return
     */
    private OnlineUser convertToOnlineUser(UserPresenceEntity entity) {
        OnlineUser user = new OnlineUser();
        user.setUserId(entity.getUserId());
        user.setUserName(entity.getUserName());
        user.setStatus(entity.getStatus());
        user.setLastActive(entity.getLastSeen());
        user.setDeviceType(entity.getDeviceType());
        user.setInCall(entity.getCurrentCallId() != null);

        if(user.getInCall()){
            CallSession session = callSessionService.getSession(entity.getCurrentCallId());
            user.setTargetUserId(session.getCalleeId());
            user.setTargetUserName(session.getCalleeName());
        }
        return user;
    }
}
