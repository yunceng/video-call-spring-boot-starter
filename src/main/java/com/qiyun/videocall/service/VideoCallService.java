package com.qiyun.videocall.service;

import com.qiyun.videocall.model.dto.*;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.model.vo.IceServer;

import java.util.List;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日15 15:41
 * @descriptor
 */
public interface VideoCallService {

    /**
     * 发起通话
     *
     * @param request
     * @return
     */
    CallResponse initiateCall(CallRequest request);

    /**
     * 接听通话
     *
     * @param callId
     * @return
     */
    CallResponse acceptCall(String callId);

    /**
     * 拒绝通话
     *
     * @param callId
     * @param reason
     * @return
     */
    CallResponse rejectCall(String callId, String reason);

    /**
     * 结束通话
     *
     * @param callId
     * @param endReason
     * @return
     */
    CallResponse endCall(String callId, String callerId, String endReason, Boolean sendWsMsg);

    /**
     * 获取ice服务器
     *
     * @return
     */
    List<IceServer> getIceServers();

    /**
     * 获取在线用户
     *
     * @return
     */
    List<OnlineUser> getOnlineUsers();

    /**
     * 获取用户状态
     *
     * @param userId
     * @return
     */
    UserStatus getUserStatus(String userId);



    /**
     * 获取当前通话
     *
     * @param userId
     * @return
     */
    CallSession getCurrentCall(String userId);

    /**
     * 获取用户通话历史
     *
     * @param userId
     * @param limit
     * @return
     */
    List<CallSession> getUserCallHistory(String userId, int limit);

    /**
     * 处理offer sdp
     *
     * @param targetUserId
     * @param offer
     */
    void handleOfferSdp(String targetUserId, VideoCallSocketMessage.Offer offer);

    /**
     * 处理answer sdp
     *
     * @param fromUserId
     * @param answer
     */
    void handleAnswerSdp(String fromUserId, VideoCallSocketMessage.Answer answer);

    /**
     * 取消通话
     *
     * @param callId
     * @param reason
     */
    void cancelCall(String callId, String reason);
}
