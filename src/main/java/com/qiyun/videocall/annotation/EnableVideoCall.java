package com.qiyun.videocall.annotation;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.lang.annotation.*;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月26日11 11:33
 * @descriptor
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(VideoCallConfigurationSelector.class)
@ComponentScan(basePackages = "com.qiyun.videocall")
@EnableJpaRepositories(basePackages = "com.qiyun.videocall.repository")
@EntityScan(basePackages = "com.qiyun.videocall.model.entity")
public @interface EnableVideoCall {

}
