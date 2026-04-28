package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 车辆保养DTO
 * @Author ZCone
 * @Since 2023/4/12 9:56
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarMaintenanceDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "里程数")
    private Integer mileage;

    @ApiModelProperty(value = "用户")
    private User user;
}
