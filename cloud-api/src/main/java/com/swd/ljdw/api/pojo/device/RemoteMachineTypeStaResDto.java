package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 15:42
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteMachineTypeStaResDto {

    @ApiModelProperty("设备类型")
    private Integer machineType;

    @ApiModelProperty("统计数量")
    private Integer scount;

}
