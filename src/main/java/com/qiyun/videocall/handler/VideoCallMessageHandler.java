package com.qiyun.videocall.handler;

import com.alibaba.fastjson.JSONObject;
import com.qiyun.videocall.api.UserStatusListener;
import com.qiyun.videocall.api.VideoCallUserProvider;
import com.qiyun.videocall.event.MessageType;
import com.qiyun.videocall.interceptor.ParamAuthHandshakeInterceptor;
import com.qiyun.videocall.model.dto.CallRequest;
import com.qiyun.videocall.model.dto.CallResponse;
import com.qiyun.videocall.model.dto.CallSession;
import com.qiyun.videocall.model.dto.VideoCallSocketMessage;
import com.qiyun.videocall.model.enums.CallType;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.service.UserPresenceService;
import com.qiyun.videocall.service.VideoCallService;
import com.qiyun.videocall.websocket.WebSocketSessionManagerService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.PongMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static com.qiyun.videocall.event.MessageType.SUBSCRIBE;
import static com.qiyun.videocall.event.MessageType.UNSUBSCRIBE;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日10 10:29
 * @descriptor
 */
@Slf4j
public class VideoCallMessageHandler extends TextWebSocketHandler {

    private final UserPresenceService userPresenceService;

    private final WebSocketSessionManagerService sessionManager;

    private final UserStatusListener userStatusListener;

    private final VideoCallService videoCallService;

    private final VideoCallUserProvider userProvider;

    private final ThreadPoolTaskExecutor wsTaskExecutor;

    public VideoCallMessageHandler(
            UserPresenceService userPresenceService,
            WebSocketSessionManagerService sessionManager,
            UserStatusListener userStatusListener,
            VideoCallService videoCallService,
            VideoCallUserProvider userProvider,
            ThreadPoolTaskExecutor wsTaskExecutor
    ) {
        this.userPresenceService = userPresenceService;
        this.sessionManager = sessionManager;
        this.userStatusListener = userStatusListener;
        this.videoCallService = videoCallService;
        this.userProvider = userProvider;
        this.wsTaskExecutor = wsTaskExecutor;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = (String) session.getAttributes().get(ParamAuthHandshakeInterceptor.USER_INFO);
        if (userId != null) {
            // 删除过期会话
            CallSession currentCall = this.videoCallService.getCurrentCall(userId);
            if (currentCall != null) {
                this.videoCallService.endCall(currentCall.getId(), userId, "用户重新建立连接", false);
            }
            // 更新用户在线状态
            userPresenceService.updateUserStatus(userId, UserStatus.ONLINE, null);
            userStatusListener.onUserOnline(userId, session.getId());
            // 广播用户上线通知
            CompletableFuture.runAsync(() -> this.broadcastUserStatusChange(userId, userProvider.getUserNickname(userId), UserStatus.ONLINE), wsTaskExecutor);
            //添加会话管理和会话订阅
            sessionManager.registerSession(userId, session.getId(), session);
            log.info("WebSocket连接建立: sessionId={}, userId={}", session.getId(), userId);
        } else {
            log.warn("WebSocket连接建立但未识别用户: sessionId={}", session.getId());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionUserId = sessionManager.getSessionUserId(session.getId());
        // 清理会话映射
        sessionManager.removeSession(session.getId());
        if (sessionUserId != null) {
            // 更新用户状态为离线
            userPresenceService.updateUserStatus(sessionUserId, UserStatus.OFFLINE, null);
            userStatusListener.onUserOffline(sessionUserId, session.getId());
            // 广播用户下线通知
            CompletableFuture.runAsync(() -> this.broadcastUserStatusChange(sessionUserId, userProvider.getUserNickname(sessionUserId), UserStatus.OFFLINE), wsTaskExecutor);
            // 删除会话
            CallSession currentCall = videoCallService.getCurrentCall(sessionUserId);
            if (currentCall != null) {
                videoCallService.endCall(currentCall.getId(), sessionUserId, "用户关闭连接", false);
            }
            log.info("WebSocket连接断开: sessionId={}, userId={}", session.getId(), sessionUserId);
        } else {
            log.warn("WebSocket连接断开但未找到用户映射: sessionId={}", session.getId());
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket transport error. sessionId: {}.", session.getId(), exception);
    }

    @Override
    protected void handlePongMessage(WebSocketSession session, PongMessage message) throws Exception {
        session.sendMessage(message);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 当收到客户端消息时，发布自定义事件
        try {
            String payload = message.getPayload();
            log.info("Received video-call websocket message: {}", payload);
            if (Objects.equals(payload, MessageType.PING.getType())) {
                CompletableFuture.runAsync(() -> this.handlePing(session, "pong"), wsTaskExecutor);
                return;
            }
            VideoCallSocketMessage videoCallSocketMessage = JSONObject.parseObject(payload,
                    VideoCallSocketMessage.class);
            if (Objects.equals(videoCallSocketMessage.getType(), MessageType.PING.getType())) {
                CompletableFuture.runAsync(() -> this.handlePing(session, "{\"type\":\"pong\"}"), wsTaskExecutor);
                return;
            }
            MessageType messageType = MessageType.getByType(videoCallSocketMessage.getCommandType());
            switch (messageType) {
                case CALL:
//                    this.handleCallRequest(session, videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleCallRequest(session, videoCallSocketMessage), wsTaskExecutor);
                    break;
                case ACCEPT:
//                    this.handleAccept(videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleAccept(videoCallSocketMessage), wsTaskExecutor);
                    break;
                case REJECT:
//                    this.handleReject(videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleReject(videoCallSocketMessage), wsTaskExecutor);
                    break;
                case OFFER:
//                    this.handleOffer(videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleOffer(videoCallSocketMessage), wsTaskExecutor);
                    break;
                case ANSWER:
//                    this.handleAnswer(videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleAnswer(videoCallSocketMessage), wsTaskExecutor);
                    break;
                case ICE_CANDIDATE:
//                    this.handleIceCandidate(session, videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleIceCandidate(session, videoCallSocketMessage), wsTaskExecutor);
                    break;
                case HANGUP:
//                    this.handleHangup(session, videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleHangup(session, videoCallSocketMessage), wsTaskExecutor);
                    break;
                case CANCEL:
//                    this.handleCancel(videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleCancel(videoCallSocketMessage), wsTaskExecutor);
                    break;
                case HEARTBEAT:
//                    this.handleHeartbeat(session, videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleHeartbeat(session, videoCallSocketMessage), wsTaskExecutor);
                    break;
                case SUBSCRIBE:
//                    this.handleSubscribeChangeTopic(session, SUBSCRIBE, videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleSubscribeChangeTopic(session, SUBSCRIBE, videoCallSocketMessage), wsTaskExecutor);
                    break;
                case UNSUBSCRIBE:
//                    this.handleSubscribeChangeTopic(session, UNSUBSCRIBE, videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleSubscribeChangeTopic(session, UNSUBSCRIBE, videoCallSocketMessage), wsTaskExecutor);
                    break;
                case USER_STATUS_CHANGE:
//                    this.handleUserStatusChange(videoCallSocketMessage);
                    CompletableFuture.runAsync(() -> this.handleUserStatusChange(videoCallSocketMessage), wsTaskExecutor);
                default:
                    break;
            }
        } catch (Exception e) {
            log.error("处理视频通话消息异常: {}", e.getMessage());
        }
    }

    /**
     * 处理Ping消息
     */
    public void handlePing(WebSocketSession session, String message) {
        String sessionUserId = sessionManager.getSessionUserId(session.getId());
        if(sessionUserId != null){
            userPresenceService.updateUserActivity(sessionUserId, System.currentTimeMillis());
            sessionManager.sendMessage(sessionUserId, message);
        }
    }

    /**
     * 处理用户状态变更
     */
    public void handleUserStatusChange(VideoCallSocketMessage videoCallSocketMessage) {
        VideoCallSocketMessage.UserInfo userStatusChange =
                JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                        VideoCallSocketMessage.UserInfo.class);
        this.broadcastUserStatusChange(userStatusChange.getUserId(), userStatusChange.getNickName(),
                UserStatus.valueOf(userStatusChange.getUserStatus()));
    }

    /**
     * 处理IceCandidate
     */
    public void handleIceCandidate(WebSocketSession session, VideoCallSocketMessage videoCallSocketMessage) {
        String targetUserId = videoCallSocketMessage.getTargetUserId();
        sessionManager.sendMessage(targetUserId, JSONObject.toJSONString(videoCallSocketMessage));
    }

    /**
     * 处理取消通话请求
     */
    public void handleCancel(VideoCallSocketMessage videoCallSocketMessage) {
        videoCallService.cancelCall(videoCallSocketMessage.getFromUserId(), "用户取消");
    }

    /**
     * 处理挂断通话请求
     */
    public void handleHangup(WebSocketSession session, VideoCallSocketMessage videoCallSocketMessage) {
        String userId = sessionManager.getSessionUserId(session.getId());
        if(userId != null){
            VideoCallSocketMessage.CallSession callSession =
                    JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                            VideoCallSocketMessage.CallSession.class);
            videoCallService.endCall(callSession.getCallId(), userId, "用户挂断", true);
        }
    }

    /**
     * 处理取消通话请求
     */
    public void handleReject(VideoCallSocketMessage videoCallSocketMessage) {
        VideoCallSocketMessage.CallSession callSession =
                JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                        VideoCallSocketMessage.CallSession.class);
        videoCallService.rejectCall(callSession.getCallId(), "用户拒绝");
    }

    public void handleOffer(VideoCallSocketMessage videoCallSocketMessage) {
        VideoCallSocketMessage.Offer offer =
                JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                        VideoCallSocketMessage.Offer.class);
        videoCallService.handleOfferSdp(videoCallSocketMessage.getTargetUserId(), offer);
    }

    public void handleAnswer(VideoCallSocketMessage videoCallSocketMessage) {
        VideoCallSocketMessage.Answer answer =
                JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                        VideoCallSocketMessage.Answer.class);
        videoCallService.handleAnswerSdp(videoCallSocketMessage.getFromUserId(), answer);
    }

    /**
     * 处理接听通话请求
     */
    public void handleAccept(VideoCallSocketMessage videoCallSocketMessage) {
        VideoCallSocketMessage.CallSession callSession =
                JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                        VideoCallSocketMessage.CallSession.class);
        videoCallService.acceptCall(callSession.getCallId());
    }

    /**
     * 处理通话请求
     */
    public void handleCallRequest(WebSocketSession session, VideoCallSocketMessage videoCallSocketMessage) {
        CallRequest request = new CallRequest();
        request.setCallerId(videoCallSocketMessage.getFromUserId());
        request.setCalleeId(videoCallSocketMessage.getTargetUserId());
        request.setCallType(CallType.VIDEO);
        request.setMessageType(MessageType.CALL);
        CallResponse callResponse = videoCallService.initiateCall(request);
        videoCallSocketMessage.setCommandType(MessageType.CALL_RESULT.name());
        VideoCallSocketMessage.CallResult callResult = new VideoCallSocketMessage.CallResult();
        callResult.setCallId(callResponse.getCallId());
        callResult.setSuccess(callResponse.isSuccess());
        callResult.setMessage(callResponse.getReason());
        videoCallSocketMessage.setData(JSONObject.parseObject(JSONObject.toJSONString(callResult)));
        sessionManager.sendMessage(sessionManager.getSessionUserId(session.getId()), JSONObject.toJSONString(videoCallSocketMessage));
    }

    /**
     * 处理心跳消息
     */
    public void handleHeartbeat(WebSocketSession session, VideoCallSocketMessage videoCallSocketMessage) {
        String sessionUserId = sessionManager.getSessionUserId(session.getId());
        if(sessionUserId != null){
            VideoCallSocketMessage.HeartbeatMessage heartbeatMessage =
                    JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                            VideoCallSocketMessage.HeartbeatMessage.class);
            userPresenceService.updateUserActivity(sessionUserId, heartbeatMessage.getTimestamp());
            sessionManager.sendMessage(sessionUserId, "{\"type\":\"pong\"}");
        }
    }

    /**
     * 处理订阅/取消订阅
     */
    public void handleSubscribeChangeTopic(
            WebSocketSession session, MessageType subscribe,
            VideoCallSocketMessage videoCallSocketMessage
    ) {
        String sessionUserId = sessionManager.getSessionUserId(session.getId());
        VideoCallSocketMessage.SubscribeChangeTopicMessage subscribeChangeTopicMessage =
                JSONObject.parseObject(videoCallSocketMessage.getData().toJSONString(),
                        VideoCallSocketMessage.SubscribeChangeTopicMessage.class);
        if(StringUtils.isNotBlank(sessionUserId) || StringUtils.isNotBlank(sessionUserId = subscribeChangeTopicMessage.getUserId())){
            if(subscribe == MessageType.SUBSCRIBE){
                sessionManager.subscribeTopic(sessionUserId, subscribeChangeTopicMessage.getTopic());
            }else if(subscribe == MessageType.UNSUBSCRIBE){
                sessionManager.unsubscribeTopic(sessionUserId, subscribeChangeTopicMessage.getTopic());
            }
        }
    }

    /**
     * 广播用户状态变化
     */
    private void broadcastUserStatusChange(String userId, String userName, UserStatus status) {
        try {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.USER_STATUS_CHANGE.getType());
            message.setTimestamp(System.currentTimeMillis());

            VideoCallSocketMessage.UserInfo userInfo = new VideoCallSocketMessage.UserInfo();
            userInfo.setUserId(userId);
            userInfo.setNickName(userName);
            userInfo.setChangeTime(LocalDateTime.now());
            userInfo.setUserStatus(status.getDescription());
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(userInfo)));

            sessionManager.broadcastMessage(userId, MessageType.USER_STATUS_CHANGE.getType(), JSONObject.toJSONString(message));
        } catch (Exception e) {
            log.error("广播用户状态变化失败: userId={}, status={}", userId, status, e);
        }
    }
}
