package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @author lrk
 * @date 2025/8/29
 */
@Data
@TableName("t_car_bluetooth")
public class CarBluetooth {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备号
     */
    @TableField(value = "imei")
    private String imei;

    /**
     * 设备ID
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 蓝牙模块应用业务类型，1：载重1，2：油箱1，3：油箱2
     */
    @TableField(value = "biz_type")
    private Integer bizType;

    /**
     * 蓝牙模块MAC地址
     */
    @TableField(value = "mac")
    private String mac;

    /**
     * 是否启用
     */
    @TableField(value = "enable")
    private Boolean enable;

    /**
     * 名称，比如门磁名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 配对指令serNO
     */
    @TableField(value = "pair_ser_no")
    private String pairSerNO;

    @TableField(value = "create_time")
    private Date createTime;

    @TableField(value = "update_time")
    private Date updateTime;
}
