package com.swd.ljdw.user.entity.dto.fleet;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DriveGetRequestDto extends TimeRangePageDto {

    @ApiModelProperty("组织id")
    private Long entId;
    @ApiModelProperty("司机名字")
    private String driverName;
}
