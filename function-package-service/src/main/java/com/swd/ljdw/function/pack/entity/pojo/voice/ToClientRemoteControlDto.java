package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-下发录音指令 入参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientRemoteControlDto {


    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "IMEI")
    private String imei;

    @ApiModelProperty(value = "控制类型 (0查询指令；1设置指令；2控制指令；3录音, 4 :自定义)")
    private Integer controlType;
    /**
     * 参数名
     * 意指：指令内容，例如："SOUND,30,2#"，对应VoiceMessage中的msg字段
     */
    @ApiModelProperty(value = "参数名")
    private String paramName;

    @ApiModelProperty(value = "参数值")
    private String paramValue;

    @ApiModelProperty(value = "以JsonString格式保存map")
    private String paramKv;

    @ApiModelProperty(value = "结果代码（-1：终端未回复）")
    private Integer resCode = -1;

    @ApiModelProperty(value = "指令流水号")
    private String serNO;

    @ApiModelProperty(value = "用户登录语言")
    private String lang;

    @ApiModelProperty(value = "录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音")
    private Integer voiceType;

    @ApiModelProperty(value = "录音时长  30s")
    private Integer durationTime;

    @ApiModelProperty(value = "录音品质：0.普通录音 1.高清录音")
    private Integer voiceQuality;
}
