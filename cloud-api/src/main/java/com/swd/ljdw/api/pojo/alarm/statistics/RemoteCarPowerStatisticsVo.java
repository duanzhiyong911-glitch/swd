package com.swd.ljdw.api.pojo.alarm.statistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 充电统计vo
 * @Author ZCone
 * @Since 2023/5/25 15:00
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarPowerStatisticsVo {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("imei号")
    private String imei;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("车辆充电状态：-1.无效 0.初始值 1.未充电 2.交流充电中 3.直流充电中 4.充电完成")
    private Integer chargingStatus;

    @ApiModelProperty("开始电量（%）")
    private Integer startPowerPercent;

    @ApiModelProperty("充电开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date chargingStartTime;

    @ApiModelProperty("结束电量（%）")
    private Integer endPowerPercent;

    @ApiModelProperty("充电结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date chargingEndTime;

    @ApiModelProperty("累计充电量（%）")
    private Integer accumPowerPercent;

    @ApiModelProperty("累计充电时间（min）")
    private Integer accumChargingTime;

    @ApiModelProperty("经度")
    private Double lon;

    @ApiModelProperty("校准经度")
    private Double lonc;

    @ApiModelProperty("纬度")
    private Double lat;

    @ApiModelProperty("校准纬度")
    private Double latc;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}
