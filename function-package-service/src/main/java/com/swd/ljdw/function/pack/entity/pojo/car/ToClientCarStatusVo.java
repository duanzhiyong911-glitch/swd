package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-车辆状态返参实体
 * @Author ZCone
 * @Since 2022/11/12 15:19
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarStatusVo {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "是否在线：1.在线 0.离线")
    private Integer online;

    @ApiModelProperty(value = "定位时间", example = "timestamp UTC")
    private Long pointTime;

    @ApiModelProperty(value = "心跳时间", example = "timestamp UTC")
    private Long heartTime;

    @ApiModelProperty(value = "静止时间", example = "timestamp UTC")
    private Long staticTime;

    @ApiModelProperty(value = "定位类型")
    private Integer pointType;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "校准经度")
    private Double lonc;

    @ApiModelProperty(value = "校准纬度")
    private Double latc;

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "运动状态")
    private Integer run;

    @ApiModelProperty(value = "方向")
    private Integer dir;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "告警")
    private String alarm;

    @ApiModelProperty(value = "扩展数据")
    private String exData;

    @ApiModelProperty(value = "网关类型")
    private String gateType;

    @ApiModelProperty(value = "原始速度")
    private Integer orginalSpeed;

    @ApiModelProperty(value = "设备类型")
    private Integer machineType;

    @ApiModelProperty(value = "acc状态 0：关, 1：开, -1:无")
    private Integer accStatus;

    @ApiModelProperty(value = "acc时间", example = "timestamp UTC")
    private long accTime;

    @ApiModelProperty(value = "是否是无线：1.是 0.否")
    private Boolean wireless;

    @ApiModelProperty(value = "设备状态：1.运动, 2.静止, 3.未定位, 4.离线, 5.怠速")
    private Integer carMotionStatus;

    /**
     * 步数(手机定位字段)
     */
    @ApiModelProperty(value = "步数(手机定位字段)")
    private Integer stepNumber;

    @ApiModelProperty(value = "远程开关机状态：1.在线 0.离线")
    private Integer remoteOfflineState;

    @ApiModelProperty(value = "设防状态：0.撤防 1.设防")
    private String defenceStatus;

}
