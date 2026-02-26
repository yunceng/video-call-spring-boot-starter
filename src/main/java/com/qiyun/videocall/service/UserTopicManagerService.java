package com.qiyun.videocall.service;

import java.util.Collection;

/**
 * @author yanan.wang
 * @version 1.0.0
 * @date 2026年02月03日10 10:28
 * @descriptor
 */
public interface UserTopicManagerService {

    /**
     * 订阅
     *
     * @param userId
     * @param topic
     */
    void subscribe(String userId, String topic);

    /**
     * 取消订阅
     *
     * @param userId
     * @param topic
     */
    void unsubscribe(String userId, String topic);

    /**
     * 获取订阅的topic
     *
     * @param userId
     * @return
     */
    Collection<String> getSubscribedTopics(String userId);
}
