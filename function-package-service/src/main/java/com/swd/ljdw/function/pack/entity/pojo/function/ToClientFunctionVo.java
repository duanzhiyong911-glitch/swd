package com.swd.ljdw.function.pack.entity.pojo.function;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ToClientFunctionVo {

    @ApiModelProperty(value = "设备id")
    private Long carId;

    @ApiModelProperty(value = "功能id")
    private Long funcId;

    @ApiModelProperty(value = "车辆功能关联id")
    private Long carFuncId;

    @ApiModelProperty(value = "是否开通 1为开通  0为未开通")
    private Integer status;

//    @ApiModelProperty(value = "定位间隔，单位：s")
//    private Integer pointInterval;
//
//    @ApiModelProperty(value = "轨迹查询范围，单位：天")
//    private Integer trackUsedDay;

    @ApiModelProperty(value = "录音余额，单位：min")
    private Long voiceBalance;

    @ApiModelProperty(value = "录音余额，单位：条")
    private Long voiceBalanceNumber;

    @ApiModelProperty(value = "录音余额流量，单位：MB")
    private BigDecimal voiceBalanceMB;

//    @ApiModelProperty(value = "功能详情id")
//    private Integer detailId;

    @ApiModelProperty(value = "录音总时长，单位：min")
    private Long voiceTotalTime;

    @ApiModelProperty(value = "录音总流量，单位：条")
    private Long voiceTotalNumber;

    @ApiModelProperty(value = "录音总流量，单位：MB")
    private BigDecimal voiceTotalMB;

    @ApiModelProperty(value = "录音已用时长，单位：min")
    private Long voiceUsedTime;

    @ApiModelProperty(value = "录音已用时长，单位：条")
    private Long voiceUsedNumber;

    @ApiModelProperty(value = "录音已用流量，单位：MB")
    private BigDecimal voiceUsedMB;

    @ApiModelProperty(value = "高清录音总时长，单位：min")
    private Long hdVoiceTotalTime;

    @ApiModelProperty(value = "高清录音总时长，单位：条")
    private Long hdVoiceTotalNumber;

    @ApiModelProperty(value = "高清录音总流量，单位：MB")
    private BigDecimal hdVoiceTotalMB;

    @ApiModelProperty(value = "高清录音已用时长，单位：min")
    private Long hdVoiceUsedTime;

    @ApiModelProperty(value = "高清录音已用时长，单位：条")
    private Long hdVoiceUsedNumber;

    @ApiModelProperty(value = "高清录音已用流量，单位：MB")
    private BigDecimal hdVoiceUsedMB;

    @ApiModelProperty(value = "高清录音余额，单位：min")
    private Long hdVoiceBalance;

    @ApiModelProperty(value = "高清录音余额，单位：条")
    private Long hdVoiceBalanceNumber;

    @ApiModelProperty(value = "高清录音流量，单位：MB")
    private BigDecimal hdVoiceBalanceMB;

    @ApiModelProperty(value = "是否无限录音：1.是 0.否")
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
