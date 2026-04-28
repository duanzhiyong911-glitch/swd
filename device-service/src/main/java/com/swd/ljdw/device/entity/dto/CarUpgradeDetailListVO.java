package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CarUpgradeDetailListVO {
    @ApiModelProperty(value = "设备总数")
    private Integer total;
    @ApiModelProperty(value = "设备列表")
    private List<CarUpgradeDetailVO> carUpgradeDetailVOList = new ArrayList<>();
}
