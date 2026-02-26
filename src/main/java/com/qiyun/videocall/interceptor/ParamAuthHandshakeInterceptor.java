package com.qiyun.videocall.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月30日15 15:20
 * @descriptor
 */
@Slf4j
public class ParamAuthHandshakeInterceptor implements HandshakeInterceptor {

    public static final String USER_INFO = "USER_INFO";

    /**
     * 握手前执行：获取请求参数，验证并绑定用户信息
     * @param request HTTP请求上下文
     * @param response HTTP响应
     * @param wsHandler WebSocket处理器
     * @param attributes WebSocket Session的属性集（用于绑定用户信息）
     * @return true=允许握手，false=拒绝握手
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
        HttpServletRequest httpRequest = servletRequest.getServletRequest();
        String userId = httpRequest.getParameter("Authorization");

        // 2. 简单校验：参数非空
        if (StringUtils.isBlank(userId) || !NumberUtils.isDigits(userId)) {
            log.info("用户未登录: userId={}", userId);
            return false;
        }
        attributes.put(USER_INFO, userId);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }
}