package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("带宽流量统计")
public class BandwidthMonthStat {

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("IMEI")
    private String imei;

    @ApiModelProperty("车牌号")
    private String carNo;

    @ApiModelProperty("标准版已用免费流量（B）")
    private Long standardFreeUsedSize = 0L;

    @ApiModelProperty("视频Pro版已用免费流量（B）")
    private Long proFreeUsedSize = 0L;

    @ApiModelProperty("视频Pro版用超流量（B）")
    private Long proOveruseSize = 0L;

    @ApiModelProperty("已用付费流量（B）")
    private Long paidUsedSize = 0L;

    @ApiModelProperty("当月付费流量总量（B）")
    private Long paidTotalSize = 0L;

    @ApiModelProperty("上月剩余付费流量（B）")
    private Long paidRolloverSize = 0L;

    @ApiModelProperty("套餐版本，1.标准版本 2.免费版本 4.视频pro版")
    private Integer packageVersion;

    @ApiModelProperty("状态：1-正常 2-带宽流量预警 3-带宽流量耗尽")
    private Integer dataStatus;

    @ApiModelProperty("所属客户id")
    private Long entId;

    @ApiModelProperty("设备类型")
    private String machineType;
} 