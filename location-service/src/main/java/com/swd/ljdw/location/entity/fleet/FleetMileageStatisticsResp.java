package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FleetMileageStatisticsResp {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("总里程（米）")
    private Integer allMileage;
    @ApiModelProperty("里程统计")
    private List<MileageStatisticsVO> mileageStatistics;
}
