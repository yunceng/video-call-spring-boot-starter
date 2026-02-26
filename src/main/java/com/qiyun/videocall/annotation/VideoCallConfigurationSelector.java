package com.qiyun.videocall.annotation;

import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.type.AnnotationMetadata;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年01月28日16 16:29
 * @descriptor
 */
public class VideoCallConfigurationSelector implements ImportSelector {
    @Override
    public String[] selectImports(AnnotationMetadata importingClassMetadata) {
        return new String[] {
                "com.qiyun.videocall.config.VideoCallAutoConfiguration"
        };
    }
}
