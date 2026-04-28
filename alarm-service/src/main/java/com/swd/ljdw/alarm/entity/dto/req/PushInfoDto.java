package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2022/1/19
 */
@Data
public class PushInfoDto {


    /** 是否打开 */
    @ApiModelProperty(value = "是否打开")
    private Boolean isOpen;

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

    @ApiModelProperty(value = "下级报警推送开关，0：关；1：开")
    private Integer subAlarmFlag;

    @ApiModelProperty(value = "下级到期提醒推送开关，0：关；1：开")
    private Integer subExpirePushFlag;

    @ApiModelProperty(value = "站内消息推送开关，0：关；1：开")
    private Integer siteMsgPushFlag;

}
