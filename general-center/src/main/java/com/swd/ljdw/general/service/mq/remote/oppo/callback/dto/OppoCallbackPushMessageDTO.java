package com.swd.ljdw.general.service.mq.remote.oppo.callback.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * OPPO推送回调消息
 */
@Getter
@Setter
public class OppoCallbackPushMessageDTO {
    private String messageId; // 到达的消息ID
    private String appId; // 对应的应用ID
    private String taskId; // 如果是广播消息，对应taskID；如果是单推消息，该字段为消息ID
    private String registrationIds; // 消息的推送目标注册ID
    private String eventTime; // 回执事件产生时间
    private String param; // 开发者指定的回执参数
    private String eventType; // 到达事件，消息到达的事件被定义为push_arrive
}
