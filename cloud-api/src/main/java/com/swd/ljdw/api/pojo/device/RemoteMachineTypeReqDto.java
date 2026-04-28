package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 16:05
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("设备类型实体")
public class RemoteMachineTypeReqDto {

    @ApiModelProperty(value = "设备类型id")
    private List<Integer> machineTypeIds;


}
