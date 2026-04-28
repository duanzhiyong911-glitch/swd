package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@ApiModel("带宽流量统计")
public class BandwidthStatVO {

    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty("车牌号")
    private String carNo;

    @ApiModelProperty("免费带宽流量已用")
    private String freeBandwidthUsed;

    @ApiModelProperty("免费带宽流量总量")
    private String freeBandwidthTotal;

    @ApiModelProperty("带宽流量包已用")
    private String packageBandwidthUsed;

    @ApiModelProperty("带宽流量包总量")
    private String packageBandwidthTotal;

    @ApiModelProperty("套餐版本，1.标准版本 2.免费版本 4.视频pro版")
    private Integer packageVersion;

    @ApiModelProperty("状态：1-正常 2-带宽流量预警 3-带宽流量耗尽")
    private Integer dataStatus;

    @ApiModelProperty("所属客户")
    private String enterpriseName;

    @ApiModelProperty("设备类型")
    private String machineType;
} 