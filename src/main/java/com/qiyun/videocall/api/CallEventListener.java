package com.qiyun.videocall.api;

import com.qiyun.videocall.model.dto.CallRequest;
import com.qiyun.videocall.model.dto.CallResponse;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:43
 * @descriptor 通话事件监听器，系统可以实现此接口以监听通话事件
 */
public interface CallEventListener {

    /**
     * 呼叫开始前
     */
    default void beforeCallInitiated(CallRequest request) {
        // 可以在此处验证呼叫权限
    }

    /**
     * 呼叫发起后
     */
    default void afterCallInitiated(String callId, CallRequest request) {
        // 可以在此处记录日志或发送通知
    }

    /**
     * 呼叫被接听后
     */
    default void onCallAnswered(String callId, CallResponse response) {
        // 可以在此处更新用户状态
    }

    /**
     * 呼叫发起者发送Offer SDP
     */
    default void onOfferSdp(String callId, CallResponse response){

    }

    /**
     * 呼叫被接听者发送Answer SDP
     */
    default void onAnswerSdp(String callId, CallResponse response){

    }

    /**
     * 呼叫被拒绝后
     */
    default void onCallRejected(String callId, String reason) {
        // 可以在此处处理拒绝逻辑
    }

    /**
     * 呼叫结束时
     */
    default void onCallEnded(String callId, String reason) {
        // 可以在此处清理资源
    }

    /**
     * 通话时长更新
     */
    default void onCallDurationUpdated(String callId, int durationSeconds) {
        // 可以在此处更新计费信息
    }

    /**
     * 通话取消
     */
    default void onCallCancel(String callId, String reason){}
}
