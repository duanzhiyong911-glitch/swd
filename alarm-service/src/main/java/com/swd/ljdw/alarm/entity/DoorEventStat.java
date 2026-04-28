package com.swd.ljdw.alarm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 开关门记录
 *
 * @author lrk
 * @date 2025/11/24
 */
@Data
@TableName("t_door_event_stat")
public class DoorEventStat {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "car_id")
    private Long carId;

    /**
     * 门磁号
     */
    @TableField(value = "door_contact_number")
    private Integer doorContactNumber;

    /**
     * 门磁名称
     */
    @TableField(value = "door_name")
    private String doorName;

    /**
     * 开门时间
     */
    @TableField(value = "door_open_time")
    private Date doorOpenTime;

    /**
     * 关门时间
     */
    @TableField(value = "door_close_time")
    private Date doorCloseTime;

    /**
     * 开门时长
     */
    @TableField(value = "door_open_duration")
    private Long doorOpenDuration;

    @TableField(value = "lon")
    private Double lon;

    @TableField(value = "lat")
    private Double lat;

}
