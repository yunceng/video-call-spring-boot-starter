package com.qiyun.videocall.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:34
 * @descriptor
 */
@Data
@Validated
@ConfigurationProperties(prefix = "video.call")
public class VideoCallProperties {

    /**
     * 是否启用视频通话功能
     */
    private boolean enabled = true;

    /**
     * WebSocket配置
     */
    private WebSocket websocket = new WebSocket();

    /**
     * ICE服务器配置
     */
    private IceServer ice = new IceServer();

    /**
     * 呼叫配置
     */
    private Call call = new Call();

    /**
     * CORS配置
     */
    private Cors cors = new Cors();

    /**
     * 安全配置
     */
    private Security security = new Security();

    @Data
    public static class WebSocket {
        private boolean enabled = true;
        private String endpoint = "/ws/video-call";
        private String[] allowedOrigins = {"*"};
        private int messageSizeLimit = 1024 * 1024; // 1MB
        private int sendBufferSizeLimit = 1024 * 1024; // 1MB
    }

    @Data
    public static class IceServer {
        private List<Server> servers = new ArrayList<>();
        private String transportPolicy = "all";
        private int candidatePoolSize = 10;

        @Data
        public static class Server {
            private String[] urls;
            private String username;
            private String credential;
        }
    }

    @Data
    public static class Call {
        private int timeoutSeconds = 300;
        private int maxDurationSeconds = 3600;
        private boolean recordingEnabled = false;
        private String recordingPath = "/tmp/video-call-recordings";
        private boolean saveToDatabase = true;
    }

    @Data
    public static class Cors {
        private boolean enabled = true;
        private String[] allowedOrigins = {"*"};
        private String[] allowedMethods = {"GET", "POST", "PUT", "DELETE", "OPTIONS"};
        private String[] allowedHeaders = {"*"};
        private boolean allowCredentials = true;
        private long maxAge = 3600L;
    }

    @Data
    public static class Security {
        private boolean enabled = false;
        private String jwtSecret = "video-call-secret-key-change-in-production";
        private long jwtExpirationMs = 86400000L;
        private String[] publicEndpoints = {"/api/video-call/ice-servers", "/ws/video-call/**"};
    }
}
