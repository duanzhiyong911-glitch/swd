package com.swd.ljdw.location.entity.fleet;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetDrivingStatisticsReq extends TimeRangePageDto {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("部门ID")
    private Long entId ;
    @ApiModelProperty("搜索内容")
    private String searchContent;
}
