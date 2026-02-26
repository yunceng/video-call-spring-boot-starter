package com.qiyun.videocall.service.impl;

import com.google.common.collect.Lists;
import com.qiyun.videocall.api.VideoCallUserProvider;
import com.qiyun.videocall.model.dto.CallRequest;
import com.qiyun.videocall.model.dto.CallSession;
import com.qiyun.videocall.model.entity.CallRecordEntity;
import com.qiyun.videocall.model.entity.CallSessionEntity;
import com.qiyun.videocall.model.enums.CallStatus;
import com.qiyun.videocall.model.enums.CallType;
import com.qiyun.videocall.repository.CallRecordRepository;
import com.qiyun.videocall.repository.CallSessionRepository;
import com.qiyun.videocall.service.CallSessionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:52
 * @descriptor
 */
@Slf4j
public class CallSessionServiceImpl implements CallSessionService {

    @Resource
    private VideoCallUserProvider userProvider;

    @Resource
    private CallSessionRepository callSessionRepository;

    @Resource
    private CallRecordRepository callRecordRepository;

    /**
     * 创建通话会话
     */
    @Override
    @Transactional
    public CallSession createSession(CallRequest request) {
        // 生成通话ID
        String callId = generateCallId();

        // 获取用户信息
        String callerName = userProvider.getUserNickname(request.getCallerId());
        String calleeName = userProvider.getUserNickname(request.getCalleeId());

        // 创建会话实体
        CallSessionEntity session = new CallSessionEntity();
        session.setId(callId);
        session.setCallerId(request.getCallerId());
        session.setCallerName(callerName);
        session.setCalleeId(request.getCalleeId());
        session.setCalleeName(calleeName);
        session.setCallType(request.getCallType() != null ? request.getCallType() : CallType.VIDEO);
        session.setStatus(CallStatus.INITIATED);
        session.setStartTime(LocalDateTime.now());

        // 保存到数据库
        CallSessionEntity savedSession = callSessionRepository.save(session);

        log.info("创建通话会话成功: callId={}, caller={}, callee={}",
                callId, request.getCallerId(), request.getCalleeId());

        return convertToDto(savedSession);
    }

    /**
     * 获取通话会话
     */
    @Override
    public CallSession getSession(String callId) {
        return callSessionRepository.findById(callId)
                .map(this::convertToDto)
                .orElse(null);
    }

    /**
     * 更新通话状态
     */
    @Override
    @Transactional
    public CallSession updateSessionStatus(String callId, CallStatus status, String sdp) {
        CallSessionEntity session = callSessionRepository.findById(callId)
                .orElseThrow(() -> new IllegalArgumentException("通话不存在: " + callId));

        session.setStatus(status);

        if(Objects.equals(CallStatus.RINGING, status) && StringUtils.isNotBlank(sdp)){
            session.setOfferSdp(sdp);
        }

        if (Objects.equals(CallStatus.ANSWERED, status) && StringUtils.isNotBlank(sdp)) {
            session.setAnswerSdp(sdp);
            session.setAnswerTime(LocalDateTime.now());
        }

        if (status.isEnded()) {
            session.setEndTime(LocalDateTime.now());
            // 计算通话时长
            if (session.getAnswerTime() != null) {
                Duration duration = Duration.between(session.getAnswerTime(), session.getEndTime());
                session.setDurationSeconds((int) duration.getSeconds());
            }

            // 创建通话记录
            createCallRecord(session);
        }

        CallSessionEntity updatedSession = callSessionRepository.save(session);

        log.info("更新通话状态成功: callId={}, status={}", callId, status);

        return convertToDto(updatedSession);
    }

    /**
     * 结束通话会话
     */
    @Override
    @Transactional
    public CallSession endSession(String callId, String endReason, int duration) {
        CallSessionEntity session = callSessionRepository.findById(callId)
                .orElseThrow(() -> new IllegalArgumentException("通话不存在: " + callId));

        session.setStatus(CallStatus.ENDED);
        session.setEndTime(LocalDateTime.now());
        session.setDurationSeconds(duration);

        // 保存结束原因到元数据
        if (endReason != null) {
            session.setMetadata("{\"endReason\":\"" + endReason + "\"}");
        }

        CallSessionEntity endedSession = callSessionRepository.save(session);

        // 创建通话记录
        createCallRecord(endedSession);

        log.info("结束通话成功: callId={}, duration={}s, reason={}",
                callId, duration, endReason);

        return convertToDto(endedSession);
    }

    /**
     * 取消通话
     */
    @Override
    @Transactional
    public CallSession cancelSession(String callId, String reason) {
        CallSessionEntity session = callSessionRepository.findById(callId)
                .orElseThrow(() -> new IllegalArgumentException("通话不存在: " + callId));

        session.setStatus(CallStatus.CANCELLED);
        session.setEndTime(LocalDateTime.now());

        if (reason != null) {
            session.setMetadata("{\"cancelReason\":\"" + reason + "\"}");
        }

        CallSessionEntity cancelledSession = callSessionRepository.save(session);

        // 创建通话记录
        createCallRecord(cancelledSession);

        log.info("取消通话成功: callId={}, reason={}", callId, reason);

        return convertToDto(cancelledSession);
    }

    /**
     * 获取用户的当前通话
     */
    @Override
    public CallSession getUserCurrentCall(String userId) {
        return callSessionRepository.findCurrentCallByUserId(userId)
                .map(this::convertToDto)
                .orElse(null);
    }

    /**
     * 获取用户通话历史
     */
    @Override
    public List<CallSession> getUserCallHistory(String userId, int limit) {
        List<CallStatus> statusList = new ArrayList<>();
        statusList.add(CallStatus.ENDED);
        statusList.add(CallStatus.REJECTED);
        statusList.add(CallStatus.CANCELLED);
        statusList.add(CallStatus.NO_ANSWER);
        return callSessionRepository.findByUserIdAndStatusIn(
                userId,
                statusList)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取进行中的通话列表
     */
    @Override
    public List<CallSession> getActiveCalls() {
        List<CallStatus> statusList = new ArrayList<>();
        statusList.add(CallStatus.INITIATED);
        statusList.add(CallStatus.ACCEPTED);
        statusList.add(CallStatus.RINGING);
        statusList.add(CallStatus.ANSWERED);
        return callSessionRepository.findByStatusIn(statusList)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 获取过期的通话会话（用于清理）
     */
    @Override
    public List<CallSession> getExpiredSessions(int timeoutMinutes) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(timeoutMinutes);
        return callSessionRepository.findByStatusInAndStartTimeBefore(Lists.newArrayList(CallStatus.INITIATED, CallStatus.ACCEPTED,
                CallStatus.RINGING), cutoffTime)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * 创建通话记录
     */
    @Override
    @Transactional
    public void createCallRecord(CallSessionEntity session) {
        CallRecordEntity record = new CallRecordEntity();
        record.setSessionId(session.getId());
        record.setCallerId(session.getCallerId());
        record.setCallerName(session.getCallerName());
        record.setCalleeId(session.getCalleeId());
        record.setCalleeName(session.getCalleeName());
        record.setCallType(session.getCallType());
        record.setStatus(session.getStatus());
        record.setStartTime(session.getStartTime());
        record.setEndTime(session.getEndTime());
        record.setDurationSeconds(session.getDurationSeconds());
        record.setIsRecorded(false);

        if (session.getRecordingUrl() != null) {
            record.setIsRecorded(true);
            record.setRecordingUrl(session.getRecordingUrl());
        }

        callRecordRepository.save(record);

        log.debug("创建通话记录成功: callId={}, status={}", session.getId(), session.getStatus());
    }

    /**
     * 清理过期会话（定时任务）
     */
    @Scheduled(fixedDelay = 30000) // 每30执行一次
    @Transactional
    @Override
    public void cleanupExpiredSessions() {
        try {
            // 清理5分钟前的未完成会话
            LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(5);
            List<CallSessionEntity> expiredSessions = callSessionRepository
                    .findByStatusInAndStartTimeBefore(Lists.newArrayList(CallStatus.INITIATED, CallStatus.ACCEPTED,
                            CallStatus.RINGING), cutoffTime);

            for (CallSessionEntity session : expiredSessions) {
                session.setStatus(CallStatus.CANCELLED);
                session.setEndTime(LocalDateTime.now());
                session.setMetadata("{\"cleanupReason\":\"expired\"}");

                // 创建通话记录
                createCallRecord(session);

                log.info("清理过期会话: callId={}, startTime={}",
                        session.getId(), session.getStartTime());
            }

            callSessionRepository.saveAll(expiredSessions);

            // 清理24小时前的已完成会话
            LocalDateTime recordCutoffTime = LocalDateTime.now().minusHours(24);
            List<CallSessionEntity> oldSessions = callSessionRepository
                    .findByStatusInAndStartTimeBefore(Collections.singleton(CallStatus.ENDED), recordCutoffTime);

            if (!oldSessions.isEmpty()) {
                callSessionRepository.deleteAll(oldSessions);
                log.info("清理历史会话: count={}", oldSessions.size());
            }

        } catch (Exception e) {
            log.error("清理过期会话失败", e);
        }
    }

    /**
     * 生成通话ID
     */
    private String generateCallId() {
        return "call_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 实体转DTO
     */
    private CallSession convertToDto(CallSessionEntity entity) {
        CallSession dto = new CallSession();
        dto.setId(entity.getId());
        dto.setCallerId(entity.getCallerId());
        dto.setCallerName(entity.getCallerName());
        dto.setCalleeId(entity.getCalleeId());
        dto.setCalleeName(entity.getCalleeName());
        dto.setCallType(entity.getCallType());
        dto.setStatus(entity.getStatus());
        dto.setStartTime(entity.getStartTime());
        dto.setAnswerTime(entity.getAnswerTime());
        dto.setEndTime(entity.getEndTime());
        dto.setDurationSeconds(entity.getDurationSeconds());
        dto.setRecordingUrl(entity.getRecordingUrl());
        return dto;
    }
}
