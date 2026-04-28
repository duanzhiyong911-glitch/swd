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
@ApiModel("定位监控-车辆状态返参")
public class MonitorCarStatusVo {

    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("imei号")
    private String imei;
    @ApiModelProperty("是否在线")
    private Integer online;
    @ApiModelProperty("定位时间")
    private Long pointTime;
    @ApiModelProperty("心跳时间")
    private Long heartTime;
    @ApiModelProperty("静止时间")
    private Long staticTime;
    @ApiModelProperty("定位类型")
    private Integer pointType;
    @ApiModelProperty("经度")
    private Double lon;
    @ApiModelProperty("纬度")
    private Double lat;
    @ApiModelProperty("校准经度")
    private Double lonc;
    @ApiModelProperty("校准纬度")
    private Double latc;
    @ApiModelProperty("速度")
    private Integer speed;
    @ApiModelProperty("运动状态")
    private Integer run;
    @ApiModelProperty("方向")
    private Integer dir;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("告警")
    private String alarm;
    @ApiModelProperty("扩展数据")
    private String exData;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("定位方式描述")
    private String pointTypeDes;
    @ApiModelProperty("设备类型")
    private Integer machineType;
    @ApiModelProperty("acc状态 0：关, 1：开, -1:无")
    private Integer accStatus;
    @ApiModelProperty("acc时间")
    private Long accTime;
    @ApiModelProperty("S711L型号定位包特殊字段：总里程（车机里程，车速里程，GPS里程），单位：km")
    private Double totalMileage;
    @ApiModelProperty("S711L定位包特殊字段：总里程类型（1.车机里程 2.车速里程 3.GPS里程）")
    private Integer totalMileageType;
    @ApiModelProperty("S711L定位包特殊字段：vin码")
    private String vin;
    @ApiModelProperty("是否是无线：1.是 0.否")
    private Boolean wireless;

}
