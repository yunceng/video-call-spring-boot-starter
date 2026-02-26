package com.qiyun.videocall.model.dto;

import com.qiyun.videocall.model.enums.UserStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日14 14:58
 * @descriptor
 */
@Data
public class OnlineUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户状态
     */
    private UserStatus status;

    /**
     * 最后活动时间
     */
    private LocalDateTime lastActive;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 是否正在通话中
     */
    private Boolean inCall;

    /**
     * 呼叫目标用户ID
     */
    private String targetUserId;

    /**
     * 呼叫目标用户昵称
     */
    private String targetUserName;
}
