package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CarUpgradeListVO {
    
    @ApiModelProperty(value = "总数量", dataType = "Integer")
    private Integer total;
    
    @ApiModelProperty(value = "升级记录", dataType = "List")
    private List<CarUpgradeVO> carUpgradeVOList = new ArrayList<>();
}
