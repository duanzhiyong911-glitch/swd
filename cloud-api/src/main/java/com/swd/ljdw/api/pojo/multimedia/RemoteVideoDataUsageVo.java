package com.swd.ljdw.api.pojo.multimedia;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/5/30
 */
@Data
public class RemoteVideoDataUsageVo {

    @ApiModelProperty("设备ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty("流量状态")
    private Integer dataStatus;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty("免费流量使用情况，如 6G/6G")
    private String freeDataUsage;

    @ApiModelProperty("付费流量使用情况，如 0G/4G")
    private String payDataUsage;

    @ApiModelProperty("总流量大小（免费+付费），如：10G")
    private String totalDataSize;

    @ApiModelProperty("流量使用大小，如：6G")
    private String usedDataSize;

    @ApiModelProperty("归属用户")
    private String userName;

}
