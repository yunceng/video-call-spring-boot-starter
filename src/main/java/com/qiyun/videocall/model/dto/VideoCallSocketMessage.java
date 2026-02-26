package com.qiyun.videocall.model.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日10 10:35
 * @descriptor
 */
@Data
public class VideoCallSocketMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     */
    private String type;

    /**
     * 消息类型
     */
    private String commandType;

    /**
     * 消息来源用户ID
     */
    private String fromUserId;

    /**
     * 目标用户ID
     */
    private String targetUserId;

    /**
     * 消息数据
     */
    private JSONObject data;

    /**
     * 消息时间戳
     */
    private Long timestamp;

    /**
     * 心跳消息
     */
    @Data
    public static class HeartbeatMessage implements Serializable {

        /**
         * 用户ID
         */
        private String userId;

        /**
         * 消息时间戳
         **/
        private Long timestamp;
    }

    @Data
    public static class CallSession implements Serializable {

        /**
         * 呼叫ID
         */
        private String callId;

    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class CallResult extends CallSession implements Serializable {

        /**
         * 呼叫ID
         */
        private String callId;

        /**
         * 是否成功
         *
         **/
        private Boolean success;

        /**
         * 错误信息
         */
        private String message;
    }

    @Data
    public static class ExchangeSdp implements Serializable {

        /**
         * 信令消息类型
         */
        private String type;

        /**
         * SDP
         */
        private String sdp;

    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Offer extends CallSession implements Serializable {

        /**
         * SDP
         */
        private ExchangeSdp offer;

    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Answer  extends CallSession implements Serializable {

        /**
         * SDP
         */
        private ExchangeSdp answer;

    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class IceCandidate extends CallSession implements Serializable {

        /**
         * 候选者
         */
        private Candidate candidate;

    }

    @Data
    public static class Candidate implements Serializable {

        /**
         * 候选者
         */
        private String candidate;

        /**
         * SDP MID
         */
        private String sdpMid;

        /**
         * SDP M-Line Index
         */
        private Integer sdpMLineIndex;

        /**
         * 用户名片段
         */
        private String usernameFragment;

    }

    @Data
    public static class SubscribeChangeTopicMessage implements Serializable{

        /**
         * 用户ID
         */
        private String userId;

        /**
         * 订阅的Topic
         **/
        private String topic;

        /**
         * 订阅状态
         */
        private String status;
    }

    @Data
    public static class UserInfo implements Serializable {

        /**
         * 用户ID
         */
        private String userId;

        /**
         * 用户状态
         */
        private String userStatus;

        /**
         * 用户昵称
         */
        private String nickName;

        /**
         * 状态改变时间
         */
        private LocalDateTime changeTime;
    }
}
