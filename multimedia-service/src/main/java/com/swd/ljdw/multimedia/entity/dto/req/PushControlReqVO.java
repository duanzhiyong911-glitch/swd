package com.swd.ljdw.multimedia.entity.dto.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PushControlReqVO {

    @ApiModelProperty(value = "设备号，imei")
    private String deviceId;


    @ApiModelProperty(value = "通道号")
    private Integer channelNumber;


    @ApiModelProperty(value = "控制类型：0.开始回放，1.暂停回放，2.结束回放，3.快进回放，4.关键帧快退回放，5.拖动回放，6.关键帧播放")
    private Integer controlType;

    @ApiModelProperty(value = "快进或快退倍速：0.无效，1.1倍，2.2倍，3.4倍，4.8倍，5.16倍")
    private Integer fastForwardOrRewindMultiplier;


}
