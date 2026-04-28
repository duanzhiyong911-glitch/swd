package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class HistoryTrajectoryDTO {

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    @ApiModelProperty(value = "停留标识")
    private Integer stopFlag;

    @ApiModelProperty(value = "飘移过滤")
    private Boolean filter;

    @ApiModelProperty(value = "用户时区")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "分享的序列号")
    private String shareNO;

    @ApiModelProperty(value = "时间间隔为秒", example = "60", required = false)
    private Long interval;

}
