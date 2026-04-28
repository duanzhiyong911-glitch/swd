package com.swd.ljdw.location.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 充电统计
 * @Author ZCone
 * @Since 2023/5/25 14:57
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarPowerStatistics {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("imei号")
    private String imei;

    @ApiModelProperty("车辆充电状态：-1.无效 0.初始值 1.未充电 2.交流充电中 3.直流充电中 4.充电完成")
    private Integer chargingStatus;

    @ApiModelProperty("开始电量（%）")
    private Integer startPowerPercent;

    @ApiModelProperty("充电开始时间")
    private Date chargingStartTime;

    @ApiModelProperty("结束电量（%）")
    private Integer endPowerPercent;

    @ApiModelProperty("充电结束时间")
    private Date chargingEndTime;

    @ApiModelProperty("经度")
    private Double lon;

    @ApiModelProperty("纬度")
    private Double lat;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;

}
