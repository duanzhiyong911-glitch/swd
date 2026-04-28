package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarFenceAlarmStatisticDto extends PageDto {
    @ApiModelProperty(value = "围栏名称")
    private String carFenceName;

    @ApiModelProperty(value = "围栏类型")
    private Integer carFenceType;

//    @ApiModelProperty(value = "用户ID")
//    private Long userId;
//
//    @ApiModelProperty(value = "用户类型")
//    private Integer userType;

}
