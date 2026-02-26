# <center>视频通话Spring Boot Starter</center> #


## 介绍 

当前工程提供了点对点的视频通话功能，且当前项目仅包含了服务端部分，客户端部分请自行实现。

## 功能介绍
服务端主要包含了以下功能：
1. 作为了简单的信令服务器，通过websocket进行信令的推送和连接的建立
2. 提供了简单的会话业务支持，可以获取在线用户列表、用户通话列表
3. 通过接口方式支持了扩展，具体可以通过CallEventListener、UserStatusListener、
   VideoCallUserProvider、UserTopicManagerService接口进行自定义实现
   

## 使用
1. 在项目中引用video-call-spring-boot-starter
2. 在项目启动类上添加@EnableVideoCall
3. 使用resources/migration/V1.0.0__init_video_call_tables.sql进行初始化
