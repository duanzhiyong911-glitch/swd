package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备详情列表
 * @author ZhangQin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MachineDetail {
    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "设备类型")
    private String machineType;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

}
