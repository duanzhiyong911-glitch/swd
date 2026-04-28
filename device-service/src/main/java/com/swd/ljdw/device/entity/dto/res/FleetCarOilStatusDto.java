package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarOilStatusDto {
    @ApiModelProperty("断油电状态（0解锁，1锁定,默认是0）")
    private Integer carOilStatus;
}
