package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 里程统计详单返参
 * @Author ZCone
 * @Since 2022/11/19 11:16
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientMileageDetailVo {

    @ApiModelProperty(value = "天")
    private String day;

    @ApiModelProperty(value = "里程数，单位：m")
    private Integer mileage;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "设备imei")
    private String imei;

    @ApiModelProperty(value = "超速次数")
    private Integer overSpeedCount;

    @ApiModelProperty(value = "停车次数")
    private Integer stopCount;

    @ApiModelProperty(value = "总油耗")
    private Double fuelConsumptionSum;

    @ApiModelProperty(value = "超速阀值")
    private Integer overSpeedValue;

    @ApiModelProperty(value = "用户名称")
    private String userName;

    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;

    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;
}
