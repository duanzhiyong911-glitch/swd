package com.swd.ljdw.alarm.entity.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 车辆电量统计
 * @Author ZCone
 * @Since 2023/5/24 9:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarPowerStatistics {

    /**
     * 主键id
     */
    private Long id;

    /**
     * imei号
     */
    private String imei;

    /**
     * 车辆充电状态：-1.无效 0.初始值 1.未充电 2.交流充电中 3.直流充电中 4.充电完成
     */
    private Integer chargingStatus;

    /**
     * 开始电量（%）
     */
    private Integer startPowerPercent;

    /**
     * 充电开始时间
     */
    private Date chargingStartTime;

    /**
     * 结束电量（%）
     */
    private Integer endPowerPercent;

    /**
     * 充电结束时间
     */
    private Date chargingEndTime;
    /** 累计电量百分比 */
    private Integer accumulatePowerPercent;
    /** 累计充电时长(单位:分钟) */
    private Long accumulateChargingTime;
    /**
     * 经度
     */
    private Double lon;

    /**
     * 纬度
     */
    private Double lat;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}
