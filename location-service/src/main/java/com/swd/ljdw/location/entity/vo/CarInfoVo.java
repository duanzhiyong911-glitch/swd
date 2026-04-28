package com.swd.ljdw.location.entity.vo;

import lombok.Data;

/**
 * @author ningrq
 * @date 2024-10-19
 **/
@Data
public class CarInfoVo {
    /**
     * 警报
     */
    private String idleAlarm;

    /**
     * 连续状态
     */
    private String continuousState;

    /**
     * 连续状态变化时间
     */
    private String continuousStateChangeTime;

    /**
     * ID
     */
    private String carId;

    /**
     * 当前里程开始时间
     */
    private String currentMileageStartTime;

    /**
     * 空闲时间（单位：秒）
     */
    private String idleTime;

    /**
     * 位置
     */
    private String pos;
    /**
     * 时区
     */
    private String timezone;
    
    /**
     * 设备类型id
     */
    private Integer machineTypeId;
    
    /**
     * 是否是无线设备
     */
    private Boolean wireless;

    /**
     * 副油箱开关
     */
    private String auxiliaryTankSwitch;
    /**
     * 载重配置
     */
    private String heavyDutyConfig;

    /**
     * 告警
     */
    private String alarm;
}
