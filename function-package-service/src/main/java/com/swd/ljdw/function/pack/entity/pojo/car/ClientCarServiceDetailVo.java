package com.swd.ljdw.function.pack.entity.pojo.car;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description pc端-设备服务详情vo
 * @Author ZCone
 * @Since 2023/4/20 4:54
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientCarServiceDetailVo {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "激活时间", example = "yyyy-MM-dd HH:mm:ss UTC+8")
    private String activeTime;

    @ApiModelProperty(value = "C端用户名称（手机号）")
    private String clientUserName;

    @ApiModelProperty(value = "服务状态：1.付费（服务激活） 2.已激活未付费（服务未激活）")
    private Integer serviceStatus;

    @ApiModelProperty(value = "服务有效期", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;

    @ApiModelProperty(value = "录音总时长，单位：min")
    private Long voiceTotalTime;

    @ApiModelProperty(value = "录音余额，单位：min")
    private Long voiceBalance;

    @ApiModelProperty(value = "高清录音总时长，单位：min")
    private Long hdVoiceTotalTime;

    @ApiModelProperty(value = "高清录音余额，单位：min")
    private Long hdVoiceBalance;

    @ApiModelProperty(value = "轨迹查询范围，单位：天")
    private Integer trackUsedDay;

    @ApiModelProperty(value = "最小定位时间，单位：s")
    private Integer minPointTime;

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
}
