package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteUserPushInfoVo {

    /** 用户id */
    private Long userId;
    /** 用户类型 */
    private Integer userType;
    /** 是否打开 */
    private Boolean isOpen;
    /** 铃声 */
    private Integer ring;
    /**打扰开关*/
    private Boolean disturb;
    /** 报警通知 0： 关； 1：开； */
    private Integer alarmNotify;
    /** 指令通知 0： 关； 1：开； */
    private Integer orderNotify;
    /** 录音通知 0： 关； 1：开； */
    private Integer voiceNotify;
    /** 设备离线通知 0：关； 1：开；*/
    private Integer offLineNotify;

    private Long updateTime;

    /**
     * 站内消息推送开关
     */
    private Integer siteMsgPushFlag;

    private Long fkId;

    private Integer fkIdType;

}
