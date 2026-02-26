package com.qiyun.videocall.event;

import com.qiyun.videocall.model.dto.VideoCallSocketMessage;
import org.springframework.context.ApplicationEvent;
import org.springframework.web.socket.WebSocketSession;

import java.io.Serial;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日10 10:32
 * @descriptor
 */
public class VideoCallMessageEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 视频通话消息
     */
    private final VideoCallSocketMessage message;

    /**
     * WebSocket会话
     *
     **/
    private final WebSocketSession session;


    public VideoCallMessageEvent(Object source, VideoCallSocketMessage message, WebSocketSession session) {
        super(source);
        this.message = message;
        this.session = session;
    }

    public VideoCallSocketMessage getMessage() {
        return message;
    }

    public WebSocketSession getSession() {
        return session;
    }
}
