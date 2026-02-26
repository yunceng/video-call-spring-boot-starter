package com.qiyun.videocall.controller;

import com.qiyun.videocall.model.dto.*;
import com.qiyun.videocall.model.enums.UserStatus;
import com.qiyun.videocall.model.vo.IceServer;
import com.qiyun.videocall.service.VideoCallService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:32
 * @descriptor
 */
@Slf4j
@RestController
@RequestMapping("/api/video-call")
public class CallController {

    @Autowired(required = false)
    private VideoCallService videoCallService;

    /**
     * 获取ICE服务器列表
     *
     * @return ICE服务器列表
     */
    @GetMapping("/ice-servers")
    public List<IceServer> getIceServers() {
        return videoCallService.getIceServers();
    }

    /**
     * 获取所有在线用户列表
     *
     * @return 在线用户列表
     */
    @GetMapping("/users/online")
    public List<OnlineUser> getOnlineUsers() {
        return videoCallService.getOnlineUsers();
    }

    /**
     * 获取指定用户的状态
     *
     * @param userId 用户ID
     * @return 用户状态
     */
    @GetMapping("/users/{userId}/status")
    public UserStatus getUserStatus(@PathVariable String userId) {
        return videoCallService.getUserStatus(userId);
    }

    /**
     * 发起通话
     *
     * @param request 通话请求
     * @return 通话会话
     */
    @PostMapping("/call/initiate")
    public CallResponse initiateCall(
            @RequestBody CallRequest request
    ) {
        CallResponse response = videoCallService.initiateCall(request);
        return response;
    }

    /**
     * 接受通话
     *
     * @param callId  通话ID
     * @return 通话会话
     */
    @PostMapping("/call/{callId}/accept")
    public CallResponse acceptCall(
            @PathVariable String callId
    ) {
        CallResponse response = videoCallService.acceptCall(callId);
        return response;
    }

    /**
     * 拒绝通话
     *
     * @param callId  通话ID
     * @param request 拒绝请求
     * @return 通话会话
     */
    @PostMapping("/call/{callId}/reject")
    public CallResponse rejectCall(
            @PathVariable String callId,
            @RequestBody RejectRequest request
    ) {
        CallResponse response = videoCallService.rejectCall(callId, request.getReason());
        return response;
    }

    /**
     * 结束通话
     *
     * @param callId  通话ID
     * @param request 结束请求
     * @return 通话会话
     */
    @PostMapping("/call/{callId}/end/{callerId}")
    public CallResponse endCall(
            @PathVariable String callId,
            @PathVariable String callerId,
            @RequestBody EndRequest request
    ) {
        CallResponse response = videoCallService.endCall(callId, callerId, request.getReason(), true);
        return response;
    }

    /**
     * 获取当前通话
     *
     * @return 当前通话会话
     */
    @GetMapping("/call/current")
    public CallSession getCurrentCall() {
        // 这里需要从安全上下文获取当前用户ID
        // 在实际项目中，您需要实现用户身份认证
        // 从安全上下文获取
        String userId = "currentUserId";
        CallSession currentCall = videoCallService.getCurrentCall(userId);
        return currentCall;
    }

    /**
     * 获取通话历史
     *
     * @param limit 返回记录数
     * @return 通话历史列表
     */
    @GetMapping("/call/history")
    public List<CallSession> getCallHistory(
            @RequestParam(defaultValue = "20") int limit
    ) {
        // 这里需要从安全上下文获取当前用户ID
        // 从安全上下文获取
        String userId = "currentUserId";
        List<CallSession> history = videoCallService.getUserCallHistory(userId, limit);
        return history;
    }
}
