package com.qiyun.videocall.model.dto;

import lombok.Data;


/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:53
 * @descriptor
 */
@Data
public class CallResponse {

    /**
     * 通话ID
     */
    private String callId;

    /**
     * 是否接受
     */
    private Boolean accepted;

    /**
     * Answer SDP（如果接受）
     */
    private String answerSdp;

    /**
     * 拒绝原因
     */
    private String reason;

    /**
     * 错误信息
     */
    private String message;

    /**
     * 通话会话
     */
    private CallSession session;

    /**
     * 是否成功
     */
    private Boolean success;


    public static CallResponse error(String reason) {
        CallResponse response = new CallResponse();
        response.setSuccess(false);
        response.setReason(reason);
        return response;
    }

    public static CallResponse success(CallSession session) {
        CallResponse response = new CallResponse();
        response.setCallId(session.getId());
        response.setAnswerSdp(session.getAnswerSdp());
        response.setSession(session);
        response.setSuccess(true);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }
}

