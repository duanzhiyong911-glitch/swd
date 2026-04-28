package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FleetExpiredCarInfoDto {

    @ApiModelProperty("过期数量")
    private Integer expiredCount;

    @ApiModelProperty("统计截止时间")
    private String expiredTime;

    @ApiModelProperty("过期设备列表")
    private List<FleetExpiredCarInfoListDto> cardList;

}
