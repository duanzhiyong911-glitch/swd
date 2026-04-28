package com.swd.ljdw.function.pack.entity.pojo.function;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description 录音余额vo
 * @Author ZCone
 * @Since 2023/4/18 0:41
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientVoiceBalanceVo {

    @ApiModelProperty(value = "设备id")
    private Long carId;

    @ApiModelProperty(value = "功能id")
    private Long funcId;

    @ApiModelProperty(value = "叠加型功能主键id")
    private Long id;

    @ApiModelProperty(value = "车辆功能关联id")
    private Long carFuncId;

    @ApiModelProperty(value = "录音余额，单位：min")
    private Long voiceBalance;

    @ApiModelProperty(value = "录音余额流量，单位：MB")
    private BigDecimal voiceBalanceMB;

    @ApiModelProperty(value = "录音总时长，单位：min")
    private Long voiceTotalTime;

    @ApiModelProperty(value = "录音总流量，单位：MB")
    private BigDecimal voiceTotalMB;

    @ApiModelProperty(value = "录音已用时长，单位：min")
    private Long voiceUsedTime;

    @ApiModelProperty(value = "录音已用流量，单位：MB")
    private BigDecimal voiceUsedMB;

    @ApiModelProperty(value = "高清录音总时长，单位：min")
    private Long hdVoiceTotalTime;

    @ApiModelProperty(value = "高清录音总流量，单位：MB")
    private BigDecimal hdVoiceTotalMB;

    @ApiModelProperty(value = "高清录音已用时长，单位：min")
    private Long hdVoiceUsedTime;

    @ApiModelProperty(value = "高清录音已用流量，单位：MB")
    private BigDecimal hdVoiceUsedMB;

    @ApiModelProperty(value = "高清录音余额，单位：min")
    private Long hdVoiceBalance;

    @ApiModelProperty(value = "高清录音流量，单位：MB")
    private BigDecimal hdVoiceBalanceMB;

    @ApiModelProperty(value = "是否无限录音：1.是 0.否")
    private Integer unlimited;

    @ApiModelProperty(value = "录音套餐类型：1.会员 2.叠加包")
    private Integer voicePackType;

    @ApiModelProperty(value = "生效时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private Date validTime;

    @ApiModelProperty(value = "过期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private Date expireTime;

}
