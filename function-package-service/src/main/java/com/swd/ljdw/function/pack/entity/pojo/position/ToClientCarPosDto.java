package com.swd.ljdw.function.pack.entity.pojo.position;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/15 14:14
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarPosDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;
}
