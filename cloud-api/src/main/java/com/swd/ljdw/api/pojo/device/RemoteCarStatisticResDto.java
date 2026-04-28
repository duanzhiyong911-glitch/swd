package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/2/18
 */
@Data
@ApiModel("部门设备统计列表响应实体")
public class RemoteCarStatisticResDto {
    @ApiModelProperty("部门id")
    private Long deptId;
    @ApiModelProperty("部门名称")
    private String deptName;
    @ApiModelProperty("直属成员数量")
    private Integer directlyEmployeeCnt;
    @ApiModelProperty("部门内设备数量")
    private Integer directlyCarCnt;
}
