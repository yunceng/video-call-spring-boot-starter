package com.qiyun.videocall.service;

import com.qiyun.videocall.model.dto.CallSession;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日15 15:37
 * @descriptor
 */
public interface SignalingService {

    void sendCallRequest(CallSession session);

    void sendCallResponse(String callId, Boolean accepted, String reason);

    void sendOfferSdp(String callId, String offerSdp);

    void sendAnswerSdp(String callId, String answerSdp);

    void sendCallEnded(String callId, String callerId, String reason);

    void sendCallTimeout(String callId);

    void sendCancel(String callId);
}
