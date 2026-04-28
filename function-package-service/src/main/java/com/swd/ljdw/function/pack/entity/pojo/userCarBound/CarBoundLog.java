package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 设备绑定日志
 *
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_car_bound_log")
public class CarBoundLog implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键id
     */
    @TableId("id")
    private Long id;

    /**
     * imei
     */
    @TableField("imei")
    private String imei;

    /**
     * 设备类型
     */
    @TableField("machine_type")
    private String machineType;

    /**
     * 设备名称
     */
    @TableField("machine_name")
    private String machineName;

    /**
     * 操作类型（0：绑定,1:解绑）
     */
    @TableField("operate_type")
    private Integer operateType;

    /**
     * 操作用户Id
     */
    @TableField("operate_user_id")
    private Long operateUserId;

    /**
     * 操作用户名称
     */
    @TableField("operate_user_name")
    private String operateUserName;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;




}
