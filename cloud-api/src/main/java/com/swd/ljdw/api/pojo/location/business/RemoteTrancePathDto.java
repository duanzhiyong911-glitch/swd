package com.swd.ljdw.api.pojo.location.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RemoteTrancePathDto {
    @ApiModelProperty(value = "车辆ID")
    private Long carId;
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

}
