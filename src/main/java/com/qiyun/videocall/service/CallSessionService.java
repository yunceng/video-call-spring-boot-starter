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

    CallSession createSession(CallRequest request);

    CallSession getSession(String callId);

    CallSession updateSessionStatus(String callId, CallStatus status, String answerSdp);

    CallSession endSession(String callId, String endReason, int duration);

    CallSession cancelSession(String callId, String reason);

    CallSession getUserCurrentCall(String userId);

    List<CallSession> getUserCallHistory(String userId, int limit);

    List<CallSession> getActiveCalls();

    List<CallSession> getExpiredSessions(int timeoutMinutes);

    void createCallRecord(CallSessionEntity session);

    void cleanupExpiredSessions();
}
