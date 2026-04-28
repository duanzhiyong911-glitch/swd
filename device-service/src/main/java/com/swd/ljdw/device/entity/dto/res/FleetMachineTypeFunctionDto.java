package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/7/8
 */
@Data
public class FleetMachineTypeFunctionDto {
    @ApiModelProperty("锁定功能（支持该功能的machineTypeId）")
    private List<Integer> lockCar;

    @ApiModelProperty("停车功能（支持该功能的machineTypeId）")
    private List<Integer> waitCar;
}
