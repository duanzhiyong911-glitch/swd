package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
public class DriveOverViewDto {
    @ApiModelProperty(value = "imei号")
    private String imei;
    @ApiModelProperty(value = "组织id")
    private long entId;
    @ApiModelProperty(value = "分组")
    private long groupId;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    /**数量*/
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;

    /**页码*/
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;

    @ApiModelProperty(value = "carId")
    private Long carId;
}
