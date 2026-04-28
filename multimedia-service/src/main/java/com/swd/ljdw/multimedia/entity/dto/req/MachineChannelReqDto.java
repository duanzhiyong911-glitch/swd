package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MachineChannelReqDto {


    /**
     * 设备型号id
     */
    @ApiModelProperty(value = "设备型号id")
    private Long machineType;

    /**
     * 通道类型
     */
    @ApiModelProperty(value = "通道类型 0 实时视频,1 视频回放")
    private Integer channelType;

}
