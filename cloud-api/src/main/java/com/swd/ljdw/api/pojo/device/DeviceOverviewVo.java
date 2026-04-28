package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/6/19
 */
@Data
@ApiModel("客户设备概览响应实体")
public class DeviceOverviewVo {
    @ApiModelProperty("设备总数")
    private Integer allCount = 0;
    @ApiModelProperty("直属设备数")
    private Integer underCount = 0;
    @ApiModelProperty("是否有下级")
    private Boolean hasChild=false;
}
