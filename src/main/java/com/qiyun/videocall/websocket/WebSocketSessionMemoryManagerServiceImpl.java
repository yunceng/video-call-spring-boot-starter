package com.qiyun.videocall.websocket;

import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.service.UserTopicManagerService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:46
 * @descriptor
 */
@Slf4j
public class WebSocketSessionMemoryManagerServiceImpl implements WebSocketSessionManagerService {

    /**
     * 端点 -> userId -> sessionId 映射
     */
    private final Map<String, String> userSessionMap = new ConcurrentHashMap<>();

    /**
     * 端点 -> sessionId -> userId 映射
     */
    private final Map<String, String> sessionUserMap = new ConcurrentHashMap<>();

    /**
     * sessionId -> WebSocketSession 映射
     */
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Resource
    private UserTopicManagerService userTopicManagerService;

    /**
     * 注册用户会话
     */
    @Override
    public void registerSession(String userId, String sessionId, WebSocketSession session) {
        String oldSessionId = userSessionMap.get(userId);
        if(oldSessionId != null){
            sessionUserMap.remove(oldSessionId);
            sessions.remove(oldSessionId);
        }
        userSessionMap.put(userId, sessionId);
        sessionUserMap.put(sessionId, userId);

        sessions.put(sessionId, session);

        log.debug("用户会话注册: userId={}, sessionId={}", userId, sessionId);
    }

    /**
     * 移除用户会话
     */
    @Override
    public void removeSession(String sessionId) {
        String userId = sessionUserMap.remove(sessionId);
        if (userId != null) {
            userSessionMap.remove(userId);
        }
        sessions.remove(sessionId);
        log.debug("用户会话移除: sessionId={}, userId={}", sessionId, userId);
    }

    @Override
    public String getUserSessionId(String userId) {
        return userSessionMap.get(userId);
    }

    @Override
    public String getSessionUserId(String sessionId) {
        return sessionUserMap.get(sessionId);
    }

    @Override
    public List<WebSocketSession> getAllSession() {
        return new ArrayList<>(sessions.values());
    }

    @Override
    public WebSocketSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    @Override
    public boolean isUserOnline(String userId) {
        return userSessionMap.containsKey(userId);
    }

    @Override
    public Set<String> getOnlineUserIds() {
        return userSessionMap.keySet();
    }

    @Override
    public UserStatus getUserStatus(String userId) {
        return isUserOnline(userId) ? UserStatus.ONLINE : UserStatus.OFFLINE;
    }

    @Override
    public void sendMessage(String userId, String message) {
        String sessionId = getUserSessionId(userId);
        if (sessionId == null) {
            log.warn("用户未登录: userId={}", userId);
            return;
        }
        WebSocketSession session = getSession(sessionId);
        if(session == null){
            return;
        }
        if(!session.isOpen()){
            this.removeSession(sessionId);
            return;
        }
        try {
            session.sendMessage(new TextMessage(message));
        } catch (Exception e) {
            log.error("发送消息失败: sessionId={}, message={}", sessionId, message, e);
        }
    }

    @Override
    public void subscribeTopic(String userId, String topic) {
        userTopicManagerService.subscribe(userId, topic);
    }

    @Override
    public void unsubscribeTopic(String userId, String topic) {
        userTopicManagerService.unsubscribe(userId, topic);
    }

    @Override
    public Collection<String> getSubscribedTopics(String userId) {
        return userTopicManagerService.getSubscribedTopics(userId);
    }

    /**
     * 广播系统消息
     */
    @Override
    public void broadcastMessage(String userId, String topic, String message) {
        List<WebSocketSession> allSession = getAllSession();
        for (WebSocketSession session : allSession) {
            try {
                if(!session.isOpen()){
                    log.info("会话已关闭: sessionId={}", session.getId());
                    this.removeSession(session.getId());
                    continue;
                }
                String sessionUserId = this.getSessionUserId(session.getId());
                if(sessionUserId == null){
                    log.info("会话所属用户不存在: sessionId={}", session.getId());
                }
                if(Objects.equals(this.getSessionUserId(session.getId()), userId)){
                    log.info("排除发送广播消息的用户: sessionId={}, topic={}", session.getId(), topic);
                    continue;
                }
                if(!userTopicManagerService.getSubscribedTopics(sessionUserId).contains(topic)){
                    log.info("用户未订阅该主题: sessionId={}, topic={}", session.getId(), topic);
                    continue;
                }
                session.sendMessage(new TextMessage(message));
            } catch (Exception e) {
                log.error("广播系统消息失败: {}", e.getMessage());
            }
        }
        log.info("广播系统消息: {}", message);
    }

    @Scheduled(cron = "0 0/5 * * * ?")
    public void printSessionInfo() {
        log.info("当前用户数: {}, 当前会话数: {}", userSessionMap.size(), sessions.size());
    }
}
