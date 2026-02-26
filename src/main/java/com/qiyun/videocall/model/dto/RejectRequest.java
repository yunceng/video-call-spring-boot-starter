package com.qiyun.videocall.model.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日16 16:02
 * @descriptor
 */
@Data
public class RejectRequest implements Serializable {


    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 拒绝原因
     */
    private String reason;
}
