package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PushTagReqDto {

    @ApiModelProperty("通道号")
    private String channelNumber;

    @ApiModelProperty("imei号")
    private String imei;
}
