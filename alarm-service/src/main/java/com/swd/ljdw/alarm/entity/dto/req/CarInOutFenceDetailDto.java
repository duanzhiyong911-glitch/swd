package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CarInOutFenceDetailDto extends PageDto {
    @ApiModelProperty(value = "设备imei")
    private String imei;
    @ApiModelProperty(value = "carId")
    private Long carId;
    @ApiModelProperty(value = "围栏名称")
    private String carFenceName;
    @ApiModelProperty(value = "围栏类型")
    private Integer carFenceType;
    @ApiModelProperty(value = "停留时间")
    private Integer duration;
//    @ApiModelProperty(value = "用户ID")
//    private Long userId;
//    @ApiModelProperty(value = "用户类型")
//    private Integer userType;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;
//    @ApiModelProperty(value = "用户IDs")
//    private List<Long> userIds;
}
