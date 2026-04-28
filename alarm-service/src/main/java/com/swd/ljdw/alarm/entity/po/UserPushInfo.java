package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/2/8
 */
@Data
public class UserPushInfo {

    /** 归属id */
    private Long fkId;
    /** 归属id类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id */
    private Integer fkIdType;

    /**
     * 是否打开
     * <p>
     * 消息推送总开关，已废弃
     */
    @Deprecated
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

    private String updateTime;

    /**
     * 下级报警推送开关
     */
    private Integer subAlarmFlag;

    /**
     * 下级到期提醒推送开关
     */
    private Integer subExpirePushFlag;

    /**
     * 站内消息推送开关
     */
    private Integer siteMsgPushFlag;
}
