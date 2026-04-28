package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CarAlarmReqDto extends UserDto {

    /** 可按设备号， IMEI, 查询 */
    @ApiModelProperty(value = "可按设备号， IMEI, 查询")
    private String search;

    /** 车辆编号*/
    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    /**告警类型， 以逗号隔开*/
    @ApiModelProperty(value = "告警类型，以逗号隔开")
    private String alarmTypes;

    /**地图类型  >> 默认百度*/
    @ApiModelProperty(value = "地图类型，默认百度")
    private Integer mapType;

    @ApiModelProperty(value = "是否聚焦")
    private Boolean focus;

    /** 目标用户 */
    @ApiModelProperty(value = "目标对象id")
    private Long targetObjectId;

    @ApiModelProperty(value = "C端绑定的carIds，多个逗号分开")
    private String boundCarIds;

}
