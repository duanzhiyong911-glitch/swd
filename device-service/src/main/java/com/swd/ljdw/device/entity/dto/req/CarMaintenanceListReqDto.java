package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/3/22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("设备详情-里程保养记录接口请求实体")
public class CarMaintenanceListReqDto extends TimeRangePageDto {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("设备名称/IMEI")
    private String machineQueryStr;
    @ApiModelProperty("所属id")
    private Long fkId;
    @ApiModelProperty("保养类型 0:综合 1:里程 2:日期 3:工时保养")
    private Integer type;
    @ApiModelProperty("保养状态 0:启用 1:关闭 2:已预警 3:已失效")
    private Integer status;
}
