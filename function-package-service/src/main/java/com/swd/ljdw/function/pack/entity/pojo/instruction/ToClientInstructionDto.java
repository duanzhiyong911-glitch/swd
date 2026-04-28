package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-指令入参
 * @Author ZCone
 * @Since 2022/11/16 11:29
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientInstructionDto {

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "控制类型：0.查询指令 1.设置指令 2.控制指令 3.录音 4.自定义", required = true)
    private Integer controlType;

    @ApiModelProperty(value = "参数名，意指：指令内容，例如：\\'SOUND,30,2#\\'，对应VoiceMessage中的msg字段")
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

    @ApiModelProperty(value = "录音类型：0.手动录音 1.开启自动录音 2.关闭自动录音")
    private Integer voiceType;

    @ApiModelProperty(value = "是否需要补发指令")
    private Boolean reissueInstructions;

}
