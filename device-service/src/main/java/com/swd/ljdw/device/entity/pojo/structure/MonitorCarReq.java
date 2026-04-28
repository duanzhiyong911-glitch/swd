package com.swd.ljdw.device.entity.pojo.structure;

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
public class MonitorCarReq {

    @ApiModelProperty("需要查询的车辆id")
    private Long carId;

}
