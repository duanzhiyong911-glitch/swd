package com.swd.ljdw.device.entity.pojo.monitor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-车辆分组入参")
public class MonitorCarGroupDto {
    
    @ApiModelProperty("组织ID")
    private Long entId;
    @ApiModelProperty("是否包含下级：1.是 0.否")
    private Integer subFlag;

    /**
     * tCar表deviceType字段 设备类型：0：普通设备 1：视频设备
     */
    @ApiModelProperty("设备类型：0：普通设备 1：视频设备")
    private Integer deviceType;

}
