package com.swd.ljdw.api.pojo.location.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 行程统计dto
 * @Author ZCone
 * @Since 2023/5/8 19:02
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticDriveSapnDto {

    @ApiModelProperty("车辆id")
    private Long carId;

    @ApiModelProperty("时间段")
    private String timeSpans;

    @ApiModelProperty("行驶间隔时长")
    private Long intervalTime;

}
