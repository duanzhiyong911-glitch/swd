package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2022/1/19
 */
@Data
public class PushInfoVo {

    /**
     * 是否打开
     * 20251014，续费优化需求废弃该总开关，默认响应true给前端
     */
    @ApiModelProperty(value = "是否打开")
    private Boolean isOpen = true;

    /** 铃声 */
    @ApiModelProperty(value = "铃声")
    private Integer ring;
    /**打扰开关*/
    @ApiModelProperty(value = "打扰开关")
    private Boolean disturb;
    /**告警打开开关*/
    @ApiModelProperty(value = "告警打开开关")
    private Integer onCount;

    /** 报警通知 0： 关； 1：开； */
    @ApiModelProperty(value = "报警通知 0： 关； 1：开； ")
    private Integer alarmNotify;
    /** 指令通知 0： 关； 1：开； */
    @ApiModelProperty(value = "指令通知 0： 关； 1：开；")
    private Integer orderNotify;
    /** 录音通知 0： 关； 1：开； */
    @ApiModelProperty(value = "录音通知 0： 关； 1：开； ")
    private Integer voiceNotify;
    /** 设备离线通知 0：关； 1：开；*/
    @ApiModelProperty(value = "设备离线通知 0：关； 1：开；")
    private Integer offLineNotify;

    @ApiModelProperty("下级告警推送开关")
    private Integer subAlarmFlag;

    @ApiModelProperty("下级到期提醒推送开关")
    private Integer subExpirePushFlag;

    @ApiModelProperty("站内消息推送开关")
    private Integer siteMsgPushFlag;

}
