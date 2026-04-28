package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 里程统计概览返参
 * @Author ZCone
 * @Since 2022/11/19 11:11
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientMileageStaVo {

    @ApiModelProperty(value = "总超速次数")
    private Integer overSpeeds;

    @ApiModelProperty(value = "总油耗")
    private Double fuelConsumptionSum;

    @ApiModelProperty(value = "总停留次数")
    private Integer stops;

    @ApiModelProperty(value = "总公里")
    private Double totalMileage;
}
