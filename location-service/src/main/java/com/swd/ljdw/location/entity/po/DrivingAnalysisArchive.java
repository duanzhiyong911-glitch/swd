package com.swd.ljdw.location.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : icxx
 * @since 2023-08-14
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_driving_analysis_archive")
public class DrivingAnalysisArchive implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 雪花id
     */
    @TableId("id")
    private Long id;

    /**
     * 设备名称
     */
    @TableField("machine_name")
    private String machineName;

    /**
     * imei号
     */
    @TableField("imei")
    private String imei;

    /**
     * 行驶时间
     */
    @TableField("driving_time")
    private Long drivingTime;

    /**
     * 里程
     */
    @TableField("mileage")
    private Integer mileage;

    /**
     * 加速次数
     */
    @TableField("acceleration_count")
    private Integer accelerationCount;

    /**
     * 减速次数
     */
    @TableField("slowdown_count")
    private Integer slowdownCount;

    /**
     * 急转弯次数
     */
    @TableField("sharpturn_count")
    private Integer sharpturnCount;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private Date startTime;

    /**
     * 开始经度
     */
    @TableField("start_lon")
    private Double startLon;

    /**
     * 开始纬度
     */
    @TableField("start_lat")
    private Double startLat;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private Date endTime;

    /**
     * 结束经度
     */
    @TableField("end_lon")
    private Double endLon;

    /**
     * 结束纬度
     */
    @TableField("end_lat")
    private Double endLat;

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
