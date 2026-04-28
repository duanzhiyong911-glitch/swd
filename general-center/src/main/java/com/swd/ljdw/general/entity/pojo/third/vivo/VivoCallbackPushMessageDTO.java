package com.swd.ljdw.general.entity.pojo.third.vivo;

import lombok.Getter;
import lombok.Setter;

/**
 * VIVO推送回调消息
 */
@Getter
@Setter
public class VivoCallbackPushMessageDTO {
    private String taskId;
    private String targets; //目标用户设备ID
    private Long ackTime; //消息到达时间
    private String param; //自定义参数(ID)
    private String ackType; //消息类型
    private String subAckType;
}
