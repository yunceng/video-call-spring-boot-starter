package com.qiyun.videocall.service;

import com.qiyun.videocall.model.dto.CallRequest;
import com.qiyun.videocall.model.dto.CallSession;
import com.qiyun.videocall.model.entity.CallSessionEntity;
import com.qiyun.videocall.model.enums.CallStatus;

import java.util.List;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日15 15:19
 * @descriptor
 */
public interface CallSessionService {

    /**
     * 创建通话会话
     *
     * @param request 通话请求
     * @return 通话会话
     */
    CallSession createSession(CallRequest request);

    /**
     * 获取通话会话
     *
     * @param callId 通话ID
     * @return 通话会话
     */
    CallSession getSession(String callId);

    /**
     * 更新通话会话状态
     *
     * @param callId 通话ID
     * @param status 通话状态
     * @return 通话会话
     */
    CallSession updateSessionStatus(String callId, CallStatus status, String answerSdp);

    /**
     * 结束通话会话
     *
     * @param callId   通话ID
     * @param reason   结束原因
     * @param duration 通话时长
     * @return 通话会话
     */
    CallSession endSession(String callId, String endReason, int duration);

    /**
     * 取消通话会话
     *
     * @param callId 通话ID
     * @param reason 取消原因
     * @return 通话会话
     */
    CallSession cancelSession(String callId, String reason);

    /**
     * 获取用户当前通话会话
     *
     * @param userId 用户ID
     * @return 通话会话
     */
    CallSession getUserCurrentCall(String userId);

    /**
     * 获取用户通话历史
     *
     * @param userId 用户ID
     * @param limit  返回记录数
     * @return 通话历史列表
     */
    List<CallSession> getUserCallHistory(String userId, int limit);

    /**
     * 获取所有活跃通话会话
     *
     * @return 活跃通话会话列表
     */
    List<CallSession> getActiveCalls();

    /**
     * 获取所有过期通话会话
     *
     * @param timeoutMinutes 过期时间（分钟）
     * @return 过期通话会话列表
     */
    List<CallSession> getExpiredSessions(int timeoutMinutes);

    /**
     * 创建通话记录
     *
     * @param session 通话会话
     */
    void createCallRecord(CallSessionEntity session);

    /**
     * 清理过期通话会话
     */
    void cleanupExpiredSessions();
}
