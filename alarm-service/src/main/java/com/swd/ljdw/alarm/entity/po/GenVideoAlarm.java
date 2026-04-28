package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

import java.util.Date;

/**
 * @author lrk
 * @since 2025/4/17
 */
@Data
public class GenVideoAlarm {

    /**
     * 告警类型
     */
    private Integer alarmType;

    /**
     * 告警时间
     */
    private Date alarmTime;

    /**
     * 定位时间
     */
    private Date pointTime;

    /**
     * 速度
     */
    private Integer speed;

    /**
     * 方向
     */
    private Integer dir;

    /**
     * 定位方式
     */
    private Integer pointType;

    /**
     * 经度
     */
    private Double lon;

    /**
     * 纬度
     */
    private Double lat;

    /**
     * 备注
     */
    private String remark;

    private Date staTime;

    /**
     * 附件批次id
     */
    private String attachmentBatchId;
}

