package com.swd.ljdw.api.pojo.multimedia.openapi;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoteMediaStartPushReqVO extends RemoteVideoInfo {

    /**
     * 唯一，用于区分每条请求
     */
    @ApiModelProperty(hidden = true)
    private String traceId;

    /**
     * 终端SIM唯一标识的ID
     */
    @ApiModelProperty(value = "终端SIM唯一标识的ID(imei号)",required = true)
    private String deviceId;

    /**
     * 设备经度
     */
    @ApiModelProperty(value = "设备经度",required = true)
    private String longitude;

    /**
     * 设备纬度
     *
     */
    @ApiModelProperty(value = "设备纬度",required = true)
    private String latitude;

    /**
     * 与deviceId唯一标识一个设备的一条流(通道号)
     */
    @ApiModelProperty(hidden = true)
    private Integer channelId;

    /**
     * 0 udp,tcp双通道, 1 tcp模式, 2 udp模式 默认为0
     */
    @ApiModelProperty(value = "0 udp,tcp双通道, 1 tcp模式, 2 udp模式 默认传1",required = true)
    private Integer transMode;

    /**
     * 默认30s, 如果30s内没有设备流推上来，会回调超时请求给业务后台
     */
    @ApiModelProperty(hidden = true)
    private Integer timeout;

}
