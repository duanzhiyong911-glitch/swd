package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/22
 */
@Data
@ApiModel("轨迹回放-获取车辆列表信息请求实体")
public class GetCarListReqDto {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("企业id")
    private Long entId;
    @ApiModelProperty("部门id")
    private Long deptId;
}
