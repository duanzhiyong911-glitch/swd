package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("设备分配列表请求实体")
public class CarAllocateReq extends TimeRangePageDto {
    /**
     * 目标部门
     */
    @ApiModelProperty("目标部门id")
    private Long targetDeptId;
}
