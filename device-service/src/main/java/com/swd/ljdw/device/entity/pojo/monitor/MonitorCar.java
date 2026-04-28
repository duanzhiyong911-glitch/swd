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
@ApiModel("定位监控-车辆信息-车辆")
public class MonitorCar {

    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("组织id")
    private Long entId;
    @ApiModelProperty("imei号")
    private String imei;
    @ApiModelProperty("车辆分组id")
    private Long carGroupId;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("设备类型")
    private Integer machineType;
    @ApiModelProperty("车辆图标")
    private Integer carType;
    @ApiModelProperty("激活时间")
    private String activeTime;
    @ApiModelProperty("服务时间")
    private String serviceTime;
    @ApiModelProperty("用户到期时间")
    private String customExpireTime;
    @ApiModelProperty("平台时间")
    private String platformTime;
    @ApiModelProperty("车辆到期状态：0.正常 1.已过期 2.缓冲期")
    private Integer serviceState;
    @ApiModelProperty("设备类型：1.普通设备，2.视频设备")
    private Integer deviceType;
    @ApiModelProperty("车牌号")
    private String carNO;
    @ApiModelProperty("设备版本")
    private Integer packVersion;
    @ApiModelProperty("sim卡号")
    private String simNO;
    @ApiModelProperty("iccid")
    private String iccid;

}
