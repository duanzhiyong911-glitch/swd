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
@ApiModel("设备分配详情请求实体")
public class CarAllocateDetailReq extends TimeRangePageDto {
    @ApiModelProperty(value = "批次号", required = true)
    private Long allocateId;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "设备类型编号")
    private Integer machineTypeId;

    @ApiModelProperty(value = "原部门id")
    private Long originDeptId;

    @ApiModelProperty("设备名称")
    private String machineName;
}
