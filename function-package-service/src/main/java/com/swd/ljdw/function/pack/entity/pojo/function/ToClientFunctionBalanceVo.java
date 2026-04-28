package com.swd.ljdw.function.pack.entity.pojo.function;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ToClientFunctionBalanceVo {

    @ApiModelProperty(value = "设备id")
    private Long carId;

    @ApiModelProperty(value = "功能id")
    private Long funcId;

    @ApiModelProperty(value = "车辆功能关联id")
    private Long carFuncId;

    @ApiModelProperty(value = "是否开通 1为开通  0为未开通")
    private Integer status;

    @ApiModelProperty(value = "录音余额")
    private String voiceBalance;

    @ApiModelProperty(value = "录音总时长")
    private String voiceTotalTime;

    @ApiModelProperty(value = "录音已用时长")
    private String voiceUsedTime;


    @ApiModelProperty(value = "高清录音总时长")
    private String hdVoiceTotalTime;


    @ApiModelProperty(value = "高清录音已用时长")
    private String hdVoiceUsedTime;


    @ApiModelProperty(value = "高清录音余额")
    private String hdVoiceBalance;

    @ApiModelProperty(value = "是否无限录音")
    private Integer unlimited;

    @ApiModelProperty(value = "无限录音过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date unlimitedExpireTime;

    @ApiModelProperty(value = "是否无限高清录音：1.是 0.否")
    private Integer hdUnlimited;

    @ApiModelProperty(value = "无限高清录音过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date hdUnlimitedExpireTime;

    @ApiModelProperty("语音余量显示类型，0：M（默认），1：分钟，2：条数")
    private Integer voiceShowType;
}
