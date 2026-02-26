package com.qiyun.videocall.config;

import com.qiyun.videocall.api.UserStatusListener;
import com.qiyun.videocall.api.VideoCallUserProvider;
import com.qiyun.videocall.handler.VideoCallMessageHandler;
import com.qiyun.videocall.interceptor.ParamAuthHandshakeInterceptor;
import com.qiyun.videocall.properties.VideoCallProperties;
import com.qiyun.videocall.service.UserPresenceService;
import com.qiyun.videocall.service.UserTopicManagerService;
import com.qiyun.videocall.service.VideoCallService;
import com.qiyun.videocall.websocket.WebSocketSessionManagerService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.concurrent.ThreadPoolExecutor;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:26
 * @descriptor
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 99)
@Configuration
@EnableWebSocket
@EnableAsync
@ConditionalOnProperty(prefix = "video.call.websocket", name = "enabled", havingValue = "true", matchIfMissing = true)
public class VideoCallWebSocketConfig implements WebSocketConfigurer, InitializingBean {

    @Resource
    private VideoCallProperties properties;

    @Resource
    private UserPresenceService userPresenceService;

    @Resource
    private WebSocketSessionManagerService sessionManager;

    @Resource
    private UserStatusListener userStatusListener;

    @Resource
    private VideoCallService videoCallService;

    @Resource
    private VideoCallUserProvider videoCallUserProvider;

    @Resource
    private UserTopicManagerService userTopicManagerService;

    private VideoCallMessageHandler videoCallMessageHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(videoCallMessageHandler, properties.getWebsocket().getEndpoint())
                .setAllowedOrigins(properties.getWebsocket().getAllowedOrigins())
                .addInterceptors(webSocketHandshakeInterceptor());
    }

    @Bean
    public HandshakeInterceptor webSocketHandshakeInterceptor() {
        return new ParamAuthHandshakeInterceptor();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        videoCallMessageHandler = new VideoCallMessageHandler(userPresenceService, sessionManager, userStatusListener,
                videoCallService, videoCallUserProvider, this.wsWorkerExecutor());
    }

    /**
     * 自定义WebSocket工作线程池
     * @return 线程池执行器
     */
    public ThreadPoolTaskExecutor wsWorkerExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数（根据业务调整，建议CPU核心数*2）
        executor.setCorePoolSize(5);
        // 最大线程数
        executor.setMaxPoolSize(10);
        // 队列容量
        executor.setQueueCapacity(100);
        // 线程空闲超时时间（秒）
        executor.setKeepAliveSeconds(60);
        // 线程名前缀（方便日志排查）
        executor.setThreadNamePrefix("ws-worker-");
        // 拒绝策略：核心线程+最大线程+队列满时，由调用线程处理（避免丢弃任务）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 初始化线程池
        executor.initialize();
        return executor;
    }
}
