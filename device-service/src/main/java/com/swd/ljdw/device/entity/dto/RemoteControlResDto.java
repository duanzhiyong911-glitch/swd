package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 远程控制返参
 * @Author ZCone
 * @Since 2023/12/18 17:09
 */
@Api(tags = "远程控制VO")
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteControlResDto {

    @ApiModelProperty(value = "序列号UUID")
    private String serNO;

    @ApiModelProperty(value = "设备是否在线：true.在线 false.离线")
    private Boolean online;

    @ApiModelProperty(value = "发送时间")
    private String sendTime;

}
