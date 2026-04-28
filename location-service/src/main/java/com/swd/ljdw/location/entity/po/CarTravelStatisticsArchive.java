package com.swd.ljdw.location.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author ch
 * @since 2024-05-09
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("tcar_travel_statistics_archive")
@ApiModel(value = "CarTravelStatisticsArchive对象", description = "")
public class CarTravelStatisticsArchive implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("自增id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("开始时间（UTC）")
    @TableField("start_time")
    private Date startTime;

    @ApiModelProperty("结束时间（UTC）")
    @TableField("end_time")
    private Date endTime;

    @ApiModelProperty("imei")
    @TableField("imei")
    private String imei;

    @ApiModelProperty("车辆id")
    @TableField("carId")
    private Long carId;

    @ApiModelProperty("运动时长（单位秒）")
    @TableField("run_time")
    private Long runTime;

    @ApiModelProperty("怠速时长（单位秒）")
    @TableField("idle_time")
    private Long idleTime;

    @ApiModelProperty("静止时长 （单位秒）")
    @TableField("stillness_time")
    private Long stillnessTime;

    @ApiModelProperty("创建时间（UTC）")
    @TableField("create_time")
    private Date createTime;
}
