package com.qiyun.videocall.config;

import com.qiyun.videocall.api.CallEventListener;
import com.qiyun.videocall.api.UserStatusListener;
import com.qiyun.videocall.api.VideoCallUserProvider;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.properties.VideoCallProperties;
import com.qiyun.videocall.service.*;
import com.qiyun.videocall.service.impl.CallSessionServiceImpl;
import com.qiyun.videocall.service.impl.SignalingServiceImpl;
import com.qiyun.videocall.service.impl.UserPresenceServiceImpl;
import com.qiyun.videocall.service.impl.VideoCallServiceImpl;
import com.qiyun.videocall.websocket.WebSocketSessionMemoryManagerServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:23
 * @descriptor
 */
@Slf4j
@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.web.socket.config.annotation.EnableWebSocket")
@EnableConfigurationProperties(VideoCallProperties.class)
@ConditionalOnProperty(prefix = "video.call", name = "enabled", havingValue = "true", matchIfMissing = true)
public class VideoCallAutoConfiguration {

    /**
     * 配置WebSocket（Spring Boot 3.x 使用 @AutoConfiguration）
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(EnableWebSocket.class)
    @ConditionalOnProperty(prefix = "video.call.websocket", name = "enabled", havingValue = "true", matchIfMissing =
            true)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    static class WebSocketAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebSocketSessionMemoryManagerServiceImpl webSocketSessionManager() {
            return new WebSocketSessionMemoryManagerServiceImpl();
        }

    }

    /**
     * 核心服务Bean
     */
    @Bean
    @ConditionalOnMissingBean
    public VideoCallService videoCallService() {
        return new VideoCallServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public SignalingService signalingService() {
        return new SignalingServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public CallSessionService callSessionService() {
        return new CallSessionServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public UserPresenceService userPresenceService() {
        return new UserPresenceServiceImpl();
    }

    /**
     * 默认用户提供者（如果用户没有提供）
     */
    @Bean
    @ConditionalOnMissingBean(VideoCallUserProvider.class)
    public VideoCallUserProvider defaultVideoCallUserProvider() {
        return new DefaultVideoCallUserProvider();
    }

    /**
     * 默认通话事件监听器（如果用户没有提供）
     */
    @Bean
    @ConditionalOnMissingBean(CallEventListener.class)
    public CallEventListener defaultCallEventListener() {
        return new DefaultCallEventListener();
    }

    /**
     * 默认用户状态监听器（如果用户没有提供）
     */
    @Bean
    @ConditionalOnMissingBean(UserStatusListener.class)
    public UserStatusListener defaultUserStatusListener() {
        return new DefaultUserStatusListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public UserTopicManagerService userTopicManagerService() {
        return new DefaultUserTopicManagerServiceImpl();
    }

    /**
     * 默认用户提供者实现
     */
    private static class DefaultVideoCallUserProvider implements VideoCallUserProvider {
        @Override
        public String getCurrentUserId() {
            return "anonymous";
        }

        @Override
        public String getUserNickname(String userId) {
            return userId;
        }

        @Override
        public boolean isUserOnline(String userId) {
            return false;
        }

        @Override
        public String getUserDeviceInfo(String userId) {
            return "Web";
        }
    }

    /**
     * 默认通话事件监听器实现
     */
    private static class DefaultCallEventListener implements CallEventListener {

    }

    /**
     * 默认用户状态监听器实现
     */
    private static class DefaultUserStatusListener implements UserStatusListener {

        @Override
        public void onUserStatusChanged(String userId, UserStatus oldStatus, UserStatus newStatus) {
            log.info("用户 {} 状态已改变：{} -> {}", userId, oldStatus.getDescription(), newStatus.getDescription());
        }

        @Override
        public void onUserOffline(String userId, String sessionId) {
            this.onUserStatusChanged(userId, UserStatus.ONLINE, UserStatus.OFFLINE);
        }

        @Override
        public void onUserOnline(String userId, String sessionId) {
            this.onUserStatusChanged(userId, UserStatus.OFFLINE, UserStatus.ONLINE);
        }
    }

    /**
     * 默认用户话题管理服务实现
     */
    private static class DefaultUserTopicManagerServiceImpl implements UserTopicManagerService {

        /**
         * 订阅关系
         */
        private static final Map<String, Set<String>> SUBSCRIBE_TOPICS = new ConcurrentHashMap<>();

        @Override
        public void subscribe(String userId, String topic) {
            SUBSCRIBE_TOPICS.computeIfAbsent(userId, k -> new HashSet<>()).add(topic);
        }

        @Override
        public void unsubscribe(String userId, String topic) {
            SUBSCRIBE_TOPICS.computeIfAbsent(userId, k -> new HashSet<>()).remove(topic);
        }

        @Override
        public Collection<String> getSubscribedTopics(String userId) {
            return SUBSCRIBE_TOPICS.getOrDefault(userId, new HashSet<>());
        }
    }
}