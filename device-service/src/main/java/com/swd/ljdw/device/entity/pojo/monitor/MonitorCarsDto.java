package com.swd.ljdw.device.entity.pojo.monitor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-车辆信息入参")
public class MonitorCarsDto {

    @ApiModelProperty("目标部门id")
    private Long targetEntId;
    @ApiModelProperty("车辆分组id")
    private String carGroupIds;
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty("排序类型：1.按设备名排序， 默认按速度排")
    private Integer orderType;
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("是否包含下级：1.是 0.否")
    private Integer subFlag;
    @ApiModelProperty("是否需要中心点判断：1.是 0.否，仅用于第一次请求时")
    private Integer centerPointFlag;
    @ApiModelProperty("设备类型 0.普通设备 1.视频设备 空：全部类型")
    private Integer deviceType;
    @ApiModelProperty("搜索的设备名或者imei")
    private String name;
    @ApiModelProperty("是否查询填充设备详情的车辆信息图片：1.是 0.否")
    private Integer isQueryDeviceImage;

}
