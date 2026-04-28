package com.swd.ljdw.general.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 导出任务关联设备表DTO
 * @Author ZCone
 * @Since 2023/7/1 16:46
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("导出任务关联设备表DTO")
public class ExportTaskCarDTO {

    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;

    @ApiModelProperty(value = "imei号", required = true)
    private String imei;

    @ApiModelProperty(value = "设备名称", required = true)
    private String machineName;

}
