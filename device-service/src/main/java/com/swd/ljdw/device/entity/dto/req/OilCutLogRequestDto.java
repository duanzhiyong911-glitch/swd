package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OilCutLogRequestDto extends TimeRangePageDto {

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty(value = "指令类型", hidden = true)
    private Integer orderType;

}
