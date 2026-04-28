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
@ApiModel("定位监控-车辆状态入参")
public class MonitorCarStatusDto {

    @ApiModelProperty("imei号")
    private String imei;

    @ApiModelProperty("地图类型")
    private Integer mapType;

}
