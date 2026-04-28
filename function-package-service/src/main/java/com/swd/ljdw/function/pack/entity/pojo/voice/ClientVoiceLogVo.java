package com.swd.ljdw.function.pack.entity.pojo.voice;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 录音日志Vo
 * @Author ZCone
 * @Since 2023/6/13 10:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientVoiceLogVo {

    @ApiModelProperty("主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("录音id")
    private String voiceId;

    @ApiModelProperty("imei号")
    private String imei;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("录音生成时间，UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date recTime;

    @ApiModelProperty("操作类型：1.删除")
    private Integer operaType;

    @ApiModelProperty("操作人id")
    private Long operaUserId;

    @ApiModelProperty("操作人昵称")
    private String operaName;

    @ApiModelProperty("操作时间，UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operaTime;

    @ApiModelProperty("创建时间，UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
