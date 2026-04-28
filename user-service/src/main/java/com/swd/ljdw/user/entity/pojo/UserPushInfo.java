package com.swd.ljdw.user.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2022/1/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPushInfo {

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

}
