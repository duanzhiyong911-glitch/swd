package com.swd.ljdw.api.pojo.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 超速详单记录表
 * </p>
 *
 * @author ch
 * @since 2025-03-18
 */
@Getter
@Setter
@Builder
@Accessors(chain = true)
@TableName("t_speeding_details_record")
@ApiModel(value = "SpeedingDetailsRecord对象", description = "超速详单记录表")
@AllArgsConstructor
@NoArgsConstructor
public class SpeedingDetailsRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("imei")
    @TableField("imei")
    private String imei;

    @ApiModelProperty("设备id")
    @TableField("car_id")
    private Long carId;

    @ApiModelProperty("设备名称")
    @TableField("machine_name")
    private String machineName;

    @ApiModelProperty("开始时间")
    @TableField("start_time")
    private Date startTime;

    @ApiModelProperty("结束时间")
    @TableField("end_time")
    private Date endTime;

    @ApiModelProperty("速度（km/h）")
    @TableField("speed")
    private Integer speed;

    @ApiModelProperty("限速（km/h)")
    @TableField("speed_limit")
    private Double speedLimit;

    @ApiModelProperty("时长")
    @TableField("duration")
    private Long duration;

    @ApiModelProperty("距离（km）")
    @TableField("distance")
    private Integer distance;

    @ApiModelProperty("开始经度")
    @TableField("start_lon")
    private Double startLon;

    @ApiModelProperty("开始纬度")
    @TableField("start_lat")
    private Double startLat;

    @ApiModelProperty("结束经度")
    @TableField("end_lon")
    private Double endLon;

    @ApiModelProperty("结束纬度")
    @TableField("end_lat")
    private Double endLat;

    @ApiModelProperty("创建时间")
    @TableField("create_time")
    private Date createTime;
}
