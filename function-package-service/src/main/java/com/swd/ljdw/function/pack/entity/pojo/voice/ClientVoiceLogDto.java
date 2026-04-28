package com.swd.ljdw.function.pack.entity.pojo.voice;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 录音日志Dto
 * @Author ZCone
 * @Since 2023/6/13 10:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("录音日志Dto")
public class ClientVoiceLogDto extends TimeRangePageDto {

    @ApiModelProperty("主键")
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
    private Date recTime;

    @ApiModelProperty("操作类型：1.删除")
    private Integer operaType;

    @ApiModelProperty("操作人id")
    private Long operaUserId;

    @ApiModelProperty("操作人昵称")
    private String operaName;

    @ApiModelProperty("操作时间，UTC")
    private Date operaTime;

    @ApiModelProperty("创建时间，UTC")
    private Date createTime;

}
