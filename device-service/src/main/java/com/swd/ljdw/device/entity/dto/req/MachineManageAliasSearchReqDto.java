package com.swd.ljdw.device.entity.dto.req;


import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MachineManageAliasSearchReqDto extends TimeRangePageDto {

    @ApiModelProperty(value = "原型号名称")
    private String machineTypeName;

    @ApiModelProperty(value = "型号别名名称")
    private String alias;

}
