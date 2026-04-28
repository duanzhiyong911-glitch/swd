package com.swd.ljdw.alarm.entity.po;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 视频设备告警事件日志表
 *
 * @TableName t_video_machine_alarm_log
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "t_video_machine_alarm_log")
public class VideoMachineAlarmLog implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 车辆id
     */
    @TableField(value = "car_id", updateStrategy = FieldStrategy.NEVER )
    private Long carId;

    /**
     * t_vedio_machine_alarm ID
     */
    @TableField(value = "alarm_id")
    private String alarmId;

    /**
     * 操作人
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 日志类型，1:生成事件；2:实时监控；3:设备监听；4:设备对讲；5:终端读播；6:处理事件
     */
    @TableField(value = "log_type")
    private Integer logType;

    /**
     * 扩展字段
     */
    @TableField(value = "content")
    private String content;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}