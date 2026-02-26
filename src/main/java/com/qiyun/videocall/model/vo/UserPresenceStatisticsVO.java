package com.qiyun.videocall.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日16 16:19
 * @descriptor
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPresenceStatisticsVO implements Serializable {

    /**
     * 总用户数
     */
    private Long totalUsers = 0L;

    /**
     * 在线用户数
     */
    private Long onlineUsers = 0L;

    /**
     * 在通话中的用户数
     */
    private Long inCallUsers = 0L;

    /**
     * 离开状态的用户数
     */
    private Long awayUsers = 0L;

    private Long timestamp = System.currentTimeMillis();
}
