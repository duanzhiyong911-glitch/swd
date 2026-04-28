package com.swd.ljdw.general.entity.pojo.third.xiaomi;

import lombok.Getter;
import lombok.Setter;

/*
 * 小米推送回调消息
 */
@Getter
@Setter
public class XiaomiCallbackPushMessageDTO {
    private String msgId;
    private String param; //自定义参数(ID)
    private String barStatus; //通知栏状态
    private Integer type; //消息类型
    private String targets; //目标用户设备ID
    private Long timestamp; //消息到达时间
}
