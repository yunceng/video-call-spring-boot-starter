package com.qiyun.videocall.websocket;

import com.qiyun.videocall.model.enums.UserStatus;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日17 17:39
 * @descriptor
 */
public interface WebSocketSessionManagerService {

    /**
     * 注册用户会话
     * @param userId
     * @param sessionId
     * @param session
     */
    void registerSession(String userId, String sessionId, WebSocketSession session);

    /**
     * 移除用户会话
     * @param sessionId
     */
    void removeSession(String sessionId);

    /**
     * 获取所有会话
     * @return
     */
    List<WebSocketSession> getAllSession();

    /**
     * 获取用户会话ID
     * @param userId
     * @return
     */
    String getUserSessionId(String userId);

    /**
     * 获取会话用户ID
     * @param sessionId
     * @return
     */
    String getSessionUserId(String sessionId);

    /**
     * 获取WebSocket会话
     * @param sessionId
     * @return
     */
    WebSocketSession getSession(String sessionId);

    /**
     * 检查用户是否在线
     * @param userId
     * @return
     */
    boolean isUserOnline(String userId);

    /**
     * 获取所有在线用户ID
     * @return
     */
    Set<String> getOnlineUserIds();

    /**
     * 获取用户状态
     * @param userId
     * @return
     */
    UserStatus getUserStatus(String userId);

    /**
     * 发送消息
     * @param sessionId
     * @param message
     */
    void sendMessage(String sessionId, String message);

    /**
     * 订阅主题
     * @param userId
     * @param topic
     */
    void subscribeTopic(String userId, String topic);

    /**
     * 取消订阅主题
     * @param userId
     * @param topic
     */
    void unsubscribeTopic(String userId, String topic);

    /**
     * 获取订阅的Topic
     * @param userId
     * @return
     */
    Collection<String> getSubscribedTopics(String userId);

    /**
     * 广播消息
     * @param userId
     * @param topic
     * @param message
     */
    void broadcastMessage(String userId, String topic, String message);
}
