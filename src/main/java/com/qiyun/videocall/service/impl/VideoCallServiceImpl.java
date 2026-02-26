package com.qiyun.videocall.service.impl;

import com.qiyun.videocall.VideoCallException;
import com.qiyun.videocall.api.CallEventListener;
import com.qiyun.videocall.api.VideoCallUserProvider;
import com.qiyun.videocall.model.dto.*;
import com.qiyun.videocall.model.enums.CallStatus;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.model.vo.IceServer;
import com.qiyun.videocall.properties.VideoCallProperties;
import com.qiyun.videocall.service.UserPresenceService;
import com.qiyun.videocall.service.VideoCallService;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:31
 * @descriptor
 */
@Slf4j
public class VideoCallServiceImpl implements VideoCallService, DisposableBean {

    @Resource
    private VideoCallUserProvider userProvider;

    @Resource
    private VideoCallProperties properties;

    @Resource
    private SignalingServiceImpl signalingService;

    @Resource
    private CallSessionServiceImpl callSessionService;

    @Resource
    private UserPresenceService userPresenceService;

    @Resource
    private CallEventListener callEventListener;

    // 呼叫超时任务
    private final Map<String, ScheduledFuture<?>> callTimeoutTasks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    /**
     * 发起呼叫
     */
    @Override
    public CallResponse initiateCall(CallRequest request) {
        try {
            callEventListener.beforeCallInitiated(request);
            // 验证呼叫方
            String callerId = request.getCallerId();
            if (!userProvider.isUserOnline(callerId)) {
                return CallResponse.error("呼叫方不在线");
            }

            // 验证被叫方
            String calleeId = request.getCalleeId();
            if (!userProvider.isUserOnline(calleeId)) {
                return CallResponse.error("被叫方不在线");
            }

            // 检查用户是否允许被呼叫
            if (!userProvider.canUserBeCalled(callerId, calleeId)) {
                return CallResponse.error("您无权呼叫此用户");
            }

            // 检查被叫方是否空闲
            if (!userPresenceService.isUserAvailable(calleeId)) {
                return CallResponse.error("对方正忙");
            }

            // 创建通话会话
            CallSession session = callSessionService.createSession(request);

            // 更新用户状态
            userPresenceService.updateUserStatus(callerId, UserStatus.CALLING, session.getId());
            userPresenceService.updateUserStatus(calleeId, UserStatus.RINGING, session.getId());

            // 发送呼叫请求
            signalingService.sendCallRequest(session);

            // 设置呼叫超时
            scheduleCallTimeout(session.getId());

            log.info("呼叫发起成功: callId={}, caller={}, callee={}",
                    session.getId(), callerId, calleeId);

            callEventListener.afterCallInitiated(session.getId(), request);
            return CallResponse.success(session);

        } catch (Exception e) {
            log.error("发起呼叫失败", e);
            return CallResponse.error("呼叫失败: " + e.getMessage());
        }
    }

    /**
     * 接听呼叫
     */
    @Override
    public CallResponse acceptCall(String callId) {
        try {
            // 获取通话会话
            CallSession session = callSessionService.getSession(callId);
            if (session == null) {
                return CallResponse.error("通话不存在");
            }

            if (session.getStatus() != CallStatus.INITIATED) {
                return CallResponse.error("通话状态不正确");
            }

            // 更新会话状态
            session = callSessionService.updateSessionStatus(callId, CallStatus.ACCEPTED, null);

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.OFFER_SDP, callId);
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.ACCEPTING, callId);

            // 发送接听响应
            signalingService.sendCallResponse(callId, true, null);

            log.info("呼叫已接听: callId={}, callee={}", callId, session.getCalleeId());

            CallResponse callResponse = CallResponse.success(session);

            callEventListener.onCallAnswered(callId, callResponse);

            return callResponse;

        } catch (Exception e) {
            log.error("接听呼叫失败", e);
            return CallResponse.error("接听失败: " + e.getMessage());
        }
    }

    @Override
    public void handleOfferSdp(String targetUserId, VideoCallSocketMessage.Offer offer) {
        try {
            // 获取通话会话
            CallSession session = callSessionService.getSession(offer.getCallId());
            if (session == null) {
                throw new VideoCallException("通话不存在");
            }

            if (session.getStatus() != CallStatus.ACCEPTED) {
                throw new VideoCallException("通话状态不正确");
            }

            // 更新会话状态
            session = callSessionService.updateSessionStatus(offer.getCallId(), CallStatus.RINGING, offer.getOffer().getSdp());

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.CONNECTING, offer.getCallId());
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.ANSWER_SDP, offer.getCallId());

            // 发送接听响应
            signalingService.sendOfferSdp(offer.getCallId(), offer.getOffer().getSdp());

            log.info("发送offerSDP: callId={}, callee={}", offer.getCallId(), session.getCalleeId());

            CallResponse callResponse = CallResponse.success(session);

            callEventListener.onOfferSdp(offer.getCallId(), callResponse);

        } catch (Exception e) {
            log.error("发送offerSDP失败", e);
        }
    }

    @Override
    public void handleAnswerSdp(String fromUserId, VideoCallSocketMessage.Answer answer) {
        try {
            // 获取通话会话
            CallSession session = callSessionService.getSession(answer.getCallId());
            if (session == null) {
                throw new VideoCallException("通话不存在");
            }

            if (session.getStatus() != CallStatus.RINGING) {
                throw new VideoCallException("通话状态不正确");
            }

            // 更新会话状态
            session = callSessionService.updateSessionStatus(answer.getCallId(), CallStatus.ANSWERED, answer.getAnswer().getSdp());

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.IN_CALL, answer.getCallId());
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.IN_CALL, answer.getCallId());

            // 发送接听响应
            signalingService.sendAnswerSdp(answer.getCallId(), answer.getAnswer().getSdp());

            log.info("发送answerSDP: callId={}, callee={}", answer.getCallId(), session.getCalleeId());

            CallResponse callResponse = CallResponse.success(session);

            callEventListener.onAnswerSdp(answer.getCallId(), callResponse);

        } catch (Exception e) {
            log.error("发送answerSDP", e);
        }
    }

    /**
     * 拒绝呼叫
     */
    @Override
    public CallResponse rejectCall(String callId, String reason) {
        try {
            CallSession session = callSessionService.getSession(callId);
            if (session == null) {
                return CallResponse.error("通话不存在");
            }

            // 更新会话状态
            session = callSessionService.updateSessionStatus(callId, CallStatus.REJECTED, null);

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.IDLE, null);
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.IDLE, null);

            // 发送拒绝响应
            signalingService.sendCallResponse(callId, false, reason);

            // 取消超时任务
            cancelCallTimeout(callId);

            log.info("呼叫已拒绝: callId={}, reason={}", callId, reason);

            callEventListener.onCallRejected(callId, reason);

            return CallResponse.success(session);

        } catch (Exception e) {
            log.error("拒绝呼叫失败", e);
            return CallResponse.error("拒绝失败: " + e.getMessage());
        }
    }

    /**
     * 结束通话
     */
    @Override
    public CallResponse endCall(String callId, String callerId, String endReason, Boolean sendWsMsg) {
        try {
            CallSession session = callSessionService.getSession(callId);
            if (session == null) {
                return CallResponse.error("通话不存在");
            }
            if(Objects.equals(session.getStatus(), CallStatus.ENDED)){
                return CallResponse.error("通话已结束");
            }

            // 计算通话时长
            int duration = 0;
            if (session.getAnswerTime() != null) {
                Duration d = Duration.between(session.getAnswerTime(), LocalDateTime.now());
                duration = (int) d.getSeconds();
            }

            // 更新会话状态
            session = callSessionService.endSession(callId, endReason, duration);

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.IDLE, null);
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.IDLE, null);

            if(sendWsMsg){
                // 发送结束通知
                signalingService.sendCallEnded(callId, callerId, endReason);
            }

            callEventListener.onCallEnded(callId, endReason);

            log.info("通话已结束: callId={}, duration={}s, reason={}",
                    callId, duration, endReason);

            return CallResponse.success(session);

        } catch (Exception e) {
            log.error("结束通话失败", e);
            return CallResponse.error("结束失败: " + e.getMessage());
        }
    }

    @Override
    public void cancelCall(String callId, String reason) {
        try {
            CallSession session = callSessionService.getSession(callId);
            if (session == null) {
                throw new VideoCallException("通话不存在");
            }

            // 更新会话状态
            session = callSessionService.updateSessionStatus(callId, CallStatus.CANCELLED, null);

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.IDLE, null);
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.IDLE, null);

            // 发送取消会话
            signalingService.sendCancel(callId);

            // 取消超时任务
            cancelCallTimeout(callId);

            log.info("呼叫已拒绝: callId={}, reason={}", callId, reason);

            callEventListener.onCallCancel(callId, reason);
        } catch (Exception e) {
            log.error("拒绝呼叫失败", e);
        }
    }

    /**
     * 获取ICE服务器配置
     */
    @Override
    public List<IceServer> getIceServers() {
        List<IceServer> servers = new ArrayList<>();

        // 从配置获取
        if (properties.getIce() != null && properties.getIce().getServers() != null) {
            for (VideoCallProperties.IceServer.Server config : properties.getIce().getServers()) {
                IceServer server = new IceServer();
                server.setUrls(config.getUrls());
                if (StringUtils.hasText(config.getUsername())) {
                    server.setUsername(config.getUsername());
                }
                if (StringUtils.hasText(config.getCredential())) {
                    server.setCredential(config.getCredential());
                }
                servers.add(server);
            }
        }

        // 如果没有配置，添加默认STUN服务器
        if (servers.isEmpty()) {
            servers.add(new IceServer(new String[]{"stun:stun.l.google.com:19302"}));
            servers.add(new IceServer(new String[]{"stun:stun1.l.google.com:19302"}));
        }

        return servers;
    }

    /**
     * 获取在线用户列表
     */
    @Override
    public List<OnlineUser> getOnlineUsers() {
        return userPresenceService.getOnlineUsers();
    }

    /**
     * 获取用户状态
     */
    @Override
    public UserStatus getUserStatus(String userId) {
        return userPresenceService.getUserStatus(userId);
    }

    /**
     * 获取当前通话
     */
    @Override
    public CallSession getCurrentCall(String userId) {
        return callSessionService.getUserCurrentCall(userId);
    }

    /**
     * 获取用户通话历史
     */
    @Override
    public List<CallSession> getUserCallHistory(String userId, int limit) {
        return callSessionService.getUserCallHistory(userId, limit);
    }

    /**
     * 设置呼叫超时
     */
    private void scheduleCallTimeout(String callId) {
        ScheduledFuture<?> future = scheduler.schedule(() -> {
            try {
                handleCallTimeout(callId);
            } catch (Exception e) {
                log.error("处理呼叫超时失败", e);
            }
        }, properties.getCall().getTimeoutSeconds(), TimeUnit.SECONDS);

        callTimeoutTasks.put(callId, future);
    }

    /**
     * 取消呼叫超时
     */
    private void cancelCallTimeout(String callId) {
        ScheduledFuture<?> future = callTimeoutTasks.remove(callId);
        if (future != null) {
            future.cancel(true);
        }
    }

    /**
     * 处理呼叫超时
     */
    private void handleCallTimeout(String callId) {
        CallSession session = callSessionService.getSession(callId);
        if (session != null && session.getStatus() == CallStatus.INITIATED) {
            log.info("呼叫超时: callId={}", callId);

            // 更新会话状态
            callSessionService.updateSessionStatus(callId, CallStatus.NO_ANSWER, null);

            // 更新用户状态
            userPresenceService.updateUserStatus(session.getCallerId(), UserStatus.IDLE, null);
            userPresenceService.updateUserStatus(session.getCalleeId(), UserStatus.IDLE, null);

            // 发送超时通知
            signalingService.sendCallTimeout(callId);

            callTimeoutTasks.remove(callId);
        }
    }

    /**
     * 清理资源
     */
    @PreDestroy
    @Override
    public void destroy() {
        log.info("VideoCallService正在关闭...");
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("VideoCallService已关闭");
    }
}
