package com.qiyun.videocall.service;

import com.qiyun.videocall.model.dto.CallSession;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日15 15:37
 * @descriptor
 */
public interface SignalingService {

    /**
     * 发送通话请求
     *
     * @param session
     */
    void sendCallRequest(CallSession session);

    /**
     * 响应通话请求
     *
     * @param callId
     * @param accepted
     * @param reason
     */
    void sendCallResponse(String callId, Boolean accepted, String reason);

    /**
     * 发送offer sdp
     *
     * @param callId
     * @param offerSdp
     */
    void sendOfferSdp(String callId, String offerSdp);

    /**
     * 响应answer sdp
     *
     * @param callId
     * @param answerSdp
     */
    void sendAnswerSdp(String callId, String answerSdp);

    /**
     * 通话结束
     *
     * @param callId
     * @param callerId
     * @param reason
     */
    void sendCallEnded(String callId, String callerId, String reason);

    /**
     * 通话超时
     *
     * @param callId
     */
    void sendCallTimeout(String callId);

    /**
     * 通话取消
     *
     * @param callId
     */
    void sendCancel(String callId);
}
