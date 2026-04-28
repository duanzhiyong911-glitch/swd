package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class CarOverviewVo {

    @ApiModelProperty(value = "设备总数")
    private Integer allCount;
    @ApiModelProperty(value = "库存数量")
    private Integer stockQuantity;
    @ApiModelProperty(value = "月增长量")
    private Integer increaseMachine;
}
