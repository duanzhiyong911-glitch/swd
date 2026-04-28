package com.swd.ljdw.device.entity.dto.req;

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
@ApiModel("监管员-定位监控-车辆信息入参")
public class FicMonitorCarsDto {
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("是否需要中心点判断：1.是 0.否，仅用于第一次请求时")
    private Integer centerPointFlag;
}
