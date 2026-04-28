package com.swd.ljdw.device.entity.fleet;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FleetExpiredCarRequestDto extends TimeRangePageDto {

    @ApiModelProperty("部门id")
    private Long entId;

}
