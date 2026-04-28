package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PullStatusToChannelDto extends PullStatusDto {

    @ApiModelProperty("通道号")
    private Integer channelNumber;

}
