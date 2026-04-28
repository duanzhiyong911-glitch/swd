package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("点名-车辆信息-车辆")
public class RollCallCarsVo{

    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("组织id")
    private Long entId;
    @ApiModelProperty("imei号")
    private String imei;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("设备类型")
    private Integer machineType;
    @ApiModelProperty("车辆图标")
    private Integer carType;
    @ApiModelProperty("车辆到期状态：0.正常 1.已过期 2.缓冲期 3.即将到期")
    private Integer serviceState;
    @ApiModelProperty("车辆到期天数")
    private Integer expireDay;
    @ApiModelProperty("设备类型：1.普通设备，2.视频设备")
    private Integer deviceType;
    @ApiModelProperty("设备类型归属")
    private Integer machineTypeAscription;
    @ApiModelProperty("车牌号")
    private String carNO;

}
