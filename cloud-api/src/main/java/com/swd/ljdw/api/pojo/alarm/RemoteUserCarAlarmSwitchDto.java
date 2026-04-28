package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/5/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteUserCarAlarmSwitchDto {

    /**
     * 用户类型
     */
    private Integer fkIdType;

    /**
     * 用户id
     */
    private Long fkId;

    /**
     * 告警类型
     */
    private Integer type;

    /**
     * 开关
     */
    private Boolean isOpen;


    /**
     * 邮件开关
     */
    private Boolean emailOpen;

    /**
     * 汽车金融开关
     */
    private Boolean financeOpen;

    /**
     * 国际化名称
     */
    private String name;

    /**
     * 事件中心实时弹窗总开关
     */
    private Boolean isToastOpen;

    /**
     * 事件中心实时弹窗事件开关
     */
    private Boolean isAlarmOpen;

    /**
     * 事件中心实时弹窗声音开关
     */
    private Boolean isVoiceOpen;

    /**
     * 事件中心实时弹窗声音总开关
     */
    private Boolean isToastVoiceOpen;

    public static RemoteUserCarAlarmSwitchDto buildDefaultEventCenterAlarmSwitchDto(Integer type) {
        RemoteUserCarAlarmSwitchDto ret = new RemoteUserCarAlarmSwitchDto();
        ret.setType(type);
        ret.setIsToastOpen(true);
        ret.setIsAlarmOpen(true);
        ret.setIsVoiceOpen(true);
        ret.setIsToastVoiceOpen(true);
        return ret;
    }

}
