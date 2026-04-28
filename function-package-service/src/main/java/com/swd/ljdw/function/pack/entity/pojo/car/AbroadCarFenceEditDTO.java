package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AbroadCarFenceEditDTO {
    @ApiModelProperty("车辆id")
    private Integer carId;
    @ApiModelProperty("围栏类型 0 : 圆形； 1: 多边形； 2： 行政区域，新增必填")
    private Integer type;
    @ApiModelProperty(value = "围栏名称", required = true)
    private String name;
    @ApiModelProperty("半径,圆形围栏必填")
    private Integer radius;
    @ApiModelProperty("经纬度点，新增必填")
    private String points;
    @ApiModelProperty(value = "进入告警开关",required = true)
    private Boolean inSwitch;
    @ApiModelProperty(value = "出去告警关闭", required = true)
    private Boolean outSwitch;
    @ApiModelProperty("是否启用：1.是 0.否")
    private Integer available;
}
