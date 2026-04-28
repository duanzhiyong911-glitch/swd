package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/4/28
 */
@Data
public class VideoDataUsageVo {

    @ApiModelProperty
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

    @ApiModelProperty("所属客户")
    private String userName;

}
