package com.qiyun.videocall.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.qiyun.videocall.VideoCallException;
import com.qiyun.videocall.event.MessageType;
import com.qiyun.videocall.model.dto.CallSession;
import com.qiyun.videocall.model.dto.VideoCallSocketMessage;
import com.qiyun.videocall.service.CallSessionService;
import com.qiyun.videocall.service.SignalingService;
import com.qiyun.videocall.websocket.WebSocketSessionManagerService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:52
 * @descriptor
 */
@Slf4j
@RequiredArgsConstructor
public class SignalingServiceImpl implements SignalingService {

    @Resource
    private WebSocketSessionManagerService sessionManager;

    @Resource
    private CallSessionService callSessionService;

    /**
     * 发送呼叫请求
     */
    @Override
    public void sendCallRequest(CallSession session) {
        String calleeSessionId = sessionManager.getUserSessionId(session.getCalleeId());
        if (calleeSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.CALL.getType());
            message.setFromUserId(session.getCallerId());
            message.setTargetUserId(session.getCalleeId());

            VideoCallSocketMessage.CallSession callSession = new VideoCallSocketMessage.CallSession();
            callSession.setCallId(session.getId());
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(callSession)));

            // 发送给被叫方
            sessionManager.sendMessage(session.getCalleeId(), JSONObject.toJSONString(message));

            log.info("发送呼叫请求成功: callId={}, caller={} -> callee={}",
                    session.getId(), session.getCallerId(), session.getCalleeId());
        } else {
            log.warn("被叫用户不在线，无法发送呼叫请求: calleeId={}", session.getCalleeId());
            throw new IllegalStateException("被叫用户不在线");
        }
    }

    /**
     * 发送呼叫响应（接听/拒绝）
     */
    @Override
    public void sendCallResponse(String callId, Boolean accepted, String reason) {
        CallSession session = callSessionService.getSession(callId);
        String callSessionId = sessionManager.getUserSessionId(session.getCallerId());
        if (callSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(accepted ? MessageType.ACCEPT.getType() :MessageType.REJECT.getType());
            message.setFromUserId(session.getCalleeId());
            message.setTargetUserId(session.getCallerId());
            VideoCallSocketMessage.CallSession callSession = new VideoCallSocketMessage.CallSession();
            callSession.setCallId(session.getId());
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(callSession)));

            // 发送给呼叫方
            sessionManager.sendMessage(session.getCallerId(), JSONObject.toJSONString(message));

            log.info("发送呼叫响应结果: callId={}, callee={} -> caller={}, accept={}",
                    session.getId(), session.getCalleeId(), session.getCallerId(), accepted);
        } else {
            log.warn("呼叫用户不在线，无法响应: callerId={}", session.getCallerId());
            throw new VideoCallException("呼叫用户不在线");
        }
    }

    @Override
    public void sendOfferSdp(String callId, String offerSdp) {
        CallSession session = callSessionService.getSession(callId);
        String callSessionId = sessionManager.getUserSessionId(session.getCalleeId());
        if (callSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.OFFER.getType());
            message.setFromUserId(session.getCallerId());
            message.setTargetUserId(session.getCalleeId());
            VideoCallSocketMessage.ExchangeSdp exchangeSdp = new VideoCallSocketMessage.ExchangeSdp();
            exchangeSdp.setSdp(offerSdp);
            exchangeSdp.setType("offer");
            VideoCallSocketMessage.Offer offer = new VideoCallSocketMessage.Offer();
            offer.setOffer(exchangeSdp);
            offer.setCallId(callId);
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(offer)));

            // 发送给被呼叫方
            sessionManager.sendMessage(session.getCalleeId(), JSONObject.toJSONString(message));

            log.info("发送offerSDP响应结果: callId={}, callee={} -> caller={}, offerSdp={}",
                    session.getId(), session.getCalleeId(), session.getCallerId(), offerSdp);
        } else {
            log.warn("发送offerSDP，被呼叫用户不在线，无法响应: calleeId={}", session.getCalleeId());
            throw new VideoCallException("发送offerSDP，被呼叫用户不在线");
        }
    }

    @Override
    public void sendAnswerSdp(String callId, String answerSdp) {
        CallSession session = callSessionService.getSession(callId);
        String callSessionId = sessionManager.getUserSessionId(session.getCallerId());
        if (callSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.ANSWER.getType());
            message.setFromUserId(session.getCalleeId());
            message.setTargetUserId(session.getCallerId());
            VideoCallSocketMessage.ExchangeSdp exchangeSdp = new VideoCallSocketMessage.ExchangeSdp();
            exchangeSdp.setSdp(answerSdp);
            exchangeSdp.setType("answer");
            VideoCallSocketMessage.Answer answer = new VideoCallSocketMessage.Answer();
            answer.setCallId(callId);
            answer.setAnswer(exchangeSdp);
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(answer)));

            // 发送给被呼叫方
            sessionManager.sendMessage(session.getCallerId(), JSONObject.toJSONString(message));

            log.info("发送answerSDP响应结果: callId={}, callee={} -> caller={}, answerSdp={}",
                    session.getId(), session.getCalleeId(), session.getCallerId(), answerSdp);
        } else {
            log.warn("发送answerSDP，呼叫用户不在线，无法响应: callerId={}", session.getCallerId());
            throw new VideoCallException("发送answerSDP，呼叫用户不在线");
        }
    }

    /**
     * 发送通话结束通知
     */
    @Override
    public void sendCallEnded(String callId, String callerId, String reason) {
        CallSession session = callSessionService.getSession(callId);
        String calleeId = Objects.equals(session.getCallerId(), callerId)
                ? session.getCalleeId() : session.getCallerId();
        String callSessionId = sessionManager.getUserSessionId(calleeId);
        if (callSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.HANGUP.getType());
            message.setFromUserId(callerId);
            message.setTargetUserId(calleeId);
            VideoCallSocketMessage.CallSession data = new VideoCallSocketMessage.CallSession();
            data.setCallId(session.getId());
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));

            // 发送给被挂断方
            sessionManager.sendMessage(calleeId, JSONObject.toJSONString(message));

            log.info("发送视频挂断请求: callId={}, callerId={}, reason={}",
                    session.getId(), callerId, reason);
        } else {
            log.warn("被挂断用户不在线，无法响应: callerId={}", calleeId);
            throw new VideoCallException("被挂断用户不在线");
        }
    }

    @Override
    public void sendCallTimeout(String callId) {
        CallSession session = callSessionService.getSession(callId);
        String callSessionId = sessionManager.getUserSessionId(session.getCallerId());
        if (callSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.TIMEOUT.getType());
            message.setFromUserId(session.getCallerId());
            VideoCallSocketMessage.CallSession data = new VideoCallSocketMessage.CallSession();
            data.setCallId(session.getId());
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));

            // 发送给被挂断方
            sessionManager.sendMessage(session.getCalleeId(), JSONObject.toJSONString(message));

            log.info("发送视频挂断请求: callId={}, calleeId={}",
                    session.getId(), session.getCalleeId());
        } else {
            log.warn("被挂断用户不在线，无法响应: calleeId={}", session.getCalleeId());
            throw new VideoCallException("被挂断用户不在线");
        }
    }

    @Override
    public void sendCancel(String callId) {
        CallSession session = callSessionService.getSession(callId);
        String callSessionId = sessionManager.getUserSessionId(session.getCalleeId());
        if (callSessionId != null) {
            VideoCallSocketMessage message = new VideoCallSocketMessage();
            message.setCommandType(MessageType.CANCEL.getType());
            message.setFromUserId(session.getCallerId());
            message.setTargetUserId(session.getCalleeId());
            VideoCallSocketMessage.CallSession data = new VideoCallSocketMessage.CallSession();
            data.setCallId(session.getId());
            message.setData(JSONObject.parseObject(JSONObject.toJSONString(data)));

            // 发送给被挂断方
            sessionManager.sendMessage(session.getCalleeId(), JSONObject.toJSONString(message));

            log.info("发送视频挂断请求: callId={}, calleeId={}",
                    session.getId(), session.getCalleeId());
        } else {
            log.warn("被挂断用户不在线，无法响应: calleeId={}", session.getCalleeId());
            throw new VideoCallException("被挂断用户不在线");
        }
    }
}