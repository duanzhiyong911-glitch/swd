package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 设备诊断
 * @Author ZCone
 * @Since 2022/11/17 17:26
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarDiagnosisResDto {

    @ApiModelProperty(value = "车辆id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "定位时间")
    private String pointDt;

    @ApiModelProperty(value = "vin码")
    private String vin;

    @ApiModelProperty(value = "总里程（车机里程，车速里程，GPS里程），由设备定位包上传，定位包单位：m，接口单位：km")
    private Double totalMileage;

    @ApiModelProperty(value = "总里程类型（1.车机里程 2.车速里程 3.GPS里程）")
    private Integer totalMileageType;

    @ApiModelProperty(value = "续航里程，定位包单位：m，接口单位：km")
    private Double enduranceMileage;

    @ApiModelProperty(value = "车辆电量，单位：%")
    private Integer vehiclePowerPercent;

    @ApiModelProperty(value = "档位")
    private String gear;

    @ApiModelProperty(value = "充电状态 -1：无效 0：初始值 1：未充电 2：交流充电中 3：直流充电中 4：充电完成")
    private Integer chargingStatus;

    @ApiModelProperty(value = "电池总电压，定位包单位：mv，接口单位：v")
    private Double vehicleVoltage;

    @ApiModelProperty(value = "动力电池充放电电流，定位包单位：mA，接口单位：A")
    private Double chargingAndDischargingCurrent;

    @ApiModelProperty(value = "转速，单位：Rpm")
    private Integer rotationalSpeed;

    @ApiModelProperty(value = "电机温度，单位：°C")
    private Integer motorTemperature;

    @ApiModelProperty(value = "脚刹 1：踩下脚刹 0：松开脚刹")
    private Integer footBrake;

    @ApiModelProperty(value = "手刹 1：拉起手刹 0：松开手刹")
    private Integer handBrake;

    @ApiModelProperty(value = "故障码个数")
    private String faultCodeCount;

    @ApiModelProperty(value = "故障码状态 0.未点亮，1.点亮")
    private String faultCodeStatus;

    @ApiModelProperty(value = "发动机负荷计算值(%)")
    private String engineLoadCalculationValue;

    @ApiModelProperty(value = "冷却液温度(°C)")
    private String coolantTemperature;

    @ApiModelProperty(value = "长期燃油修正(%)")
    private String longTermFuelCorrection;

    @ApiModelProperty(value = "进气歧管绝对压力(kPa)")
    private String absolutePressureOfIntakeManifold;

    @ApiModelProperty(value = "发动机转速(rpm)")
    private String engineSpeed;

    @ApiModelProperty(value = "第一缸点火正时提前角(%)")
    private String firingTimingAdvanceAngleOfTheFirstCylinder;

    @ApiModelProperty(value = "进气温度(°C)")
    private String intakeTemperature;

    @ApiModelProperty(value = "绝对节气门位置(%)")
    private String absoluteThrottlePosition;

    @ApiModelProperty(value = "大气压力(kPa)")
    private String atmosphericPressure;

    @ApiModelProperty(value = "环境温度(°C)")
    private String ambientTemperature;

    @ApiModelProperty(value = "主油箱油量百分比(%)")
    private String oilPercent;

    @ApiModelProperty(value = "主油箱剩余油量(升)")
    private String oil;

    @ApiModelProperty(value = "车速(Km/h)")
    private String speed;

    @ApiModelProperty(value = "燃油压力(kPa)")
    private String fuelPressure;

    @ApiModelProperty(value = "油料使用率(L/h)")
    private String fuelUsageRate;

    @ApiModelProperty(value = "空气流量(g/s)")
    private String airFlow;

    @ApiModelProperty(value = "发动机实时负载(%)")
    private String realtimeEngineLoad;

}
