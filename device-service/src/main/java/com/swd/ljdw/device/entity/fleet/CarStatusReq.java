package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 *
 * @author saiuna
 * @Date: 2021/3/24  15:35
 */
@Data
@ToString
public class CarStatusReq {

    @ApiModelProperty(value = "组织ID")
    private Long entId;
}
