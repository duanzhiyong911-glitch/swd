package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MediaPullStatusReqDto {


    /**
     * 终端SIM唯一标识的ID
     */
    @ApiModelProperty(value = "终端SIM唯一标识的ID(imei号)",required = true)
    private String deviceId;


    /**
     * 0表示实时音视频, 1表示历史回放的流
     */
    @ApiModelProperty(value = "0表示实时音视频, 1表示历史回放的流,2双向对讲，3监听",required = true)
    private Integer tag;


    /**
     * 通道号
     */
    @ApiModelProperty(value = "通道号")
    private Integer channelNumber;


    @ApiModelProperty(value = "通道号列表",required = true)
    private List<Integer> channelNumberList;
}
