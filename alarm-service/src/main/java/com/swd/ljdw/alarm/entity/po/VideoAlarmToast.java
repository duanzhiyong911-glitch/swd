package com.swd.ljdw.alarm.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 视频设备告警弹窗表
 * @TableName t_video_alarm_toast
 */
@TableName(value ="t_video_alarm_toast")
@Data
public class VideoAlarmToast implements Serializable {

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * 告警id
     */
    @TableId(value = "alarm_id")
    private String alarmId;

    /**
     * 企业id
     */
    @TableField(value = "ent_id")
    private Long entId;

    /**
     * 车辆id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 设备名称
     */
    @TableField(value = "machine_name")
    private String machineName;

    /**
     * 设备类型
     */
    @TableField(value = "machine_type")
    private Integer machineType;

    /**
     * 告警类型
     */
    @TableField(value = "alarm_type")
    private Integer alarmType;

    /**
     * 告警时间
     */
    @TableField(value = "alarm_time")
    private Date alarmTime;

    /**
     * 是否已经弹窗
     */
    @TableField(value = "is_toast")
    private Boolean isToast;
}