package com.swd.ljdw.api.pojo.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 温湿度报警记录
 * @TableName temperature_humidity_alarm
 */
@TableName(value ="temperature_humidity_alarm")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteTemperatureHumidityAlarmDto implements Serializable {
    /**
     * 
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联的设备id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 标签表主键id，为负则是主设备报警，不为负则是标签报警
     */
    @TableField(value = "label_id")
    private Long labelId;

    /**
     * 平均温度
     */
    @TableField(value = "temperature_avg")
    private Integer temperatureAvg;

    /**
     * 超温类型（1，超低温；2，超高温）
     */
    @TableField(value = "alarm_type")
    private Integer alarmType;

    /**
     * 超温时长（s）
     */
    @TableField(value = "duration")
    private Long duration;

    /**
     * 超温开始时间
     */
    @TableField(value = "start_time")
    private String startTime;

    /**
     * 超温结束时间
     */
    @TableField(value = "end_time")
    private String endTime;

    /**
     * 报警时间（创建时间）
     */
    @TableField(value = "create_time")
    private String createTime;

    /**
     * 超温地址（纬度）
     */
    @TableField(value = "lat")
    private Double lat;

    /**
     * 超温位置（经度）
     */
    @TableField(value = "lon")
    private Double lon;
    
    private Integer mapType;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}