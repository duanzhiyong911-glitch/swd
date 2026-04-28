package com.swd.ljdw.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 流量充值批次表
 * @TableName t_video_data_recharge_batch
 */
@TableName(value ="t_video_data_recharge_batch")
@Data
public class VideoDataRechargeBatch implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 批次id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 1:充值 2:回收
     */
    @TableField(value = "recharge_type")
    private Integer rechargeType;

    /**
     * 充值设备数量
     */
    @TableField(value = "car_size")
    private Integer carSize;

    /**
     * 批次相关的车辆ID列表，以逗号分隔
     * 例如：1,2,3,4,5
     */
    @TableField(value = "car_ids")
    private String carIds;

    /**
     * 操作人
     */
    @TableField(value = "operator")
    private String operator;

    /**
     * 操作账号
     */
    @TableField(value = "user_name")
    private String userName;

    /**
     * 操作时间
     */
    @TableField(value = "operator_date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date operatorDate;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}