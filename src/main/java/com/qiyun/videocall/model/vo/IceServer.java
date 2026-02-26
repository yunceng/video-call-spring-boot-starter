package com.qiyun.videocall.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日15 15:48
 * @descriptor
 */
@Data
public class IceServer implements Serializable {

    private String[] urls;

    private String username;

    private String credential;

    public IceServer() {
    }

    public IceServer(String[] urls) {
        this.urls = urls;
    }
}
