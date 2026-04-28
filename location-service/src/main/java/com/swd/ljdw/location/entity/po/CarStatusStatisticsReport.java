package com.swd.ljdw.location.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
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
 * @since 2024-05-07
 */
@Getter
@Setter
@Builder
@Accessors(chain = true)
@TableName("tcar_status_statistics_report")
@ApiModel(value = "TcarStatusStatisticsReport对象", description = "")
public class CarStatusStatisticsReport implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("统计类型(0:ACC开启统计、1:ACC关闭统计、2:超速统计、3:怠速统计、4:AC开统计、5:离线统计)")
    @TableField("type")
    private Integer type;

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

    @ApiModelProperty("持续时间（记录秒）")
    @TableField("duration")
    private String duration;

    @ApiModelProperty("里程（米）")
    @TableField("mileage")
    private Integer mileage;

    @ApiModelProperty("油耗")
    @TableField("oil")
    private Integer oil;

    @ApiModelProperty("经纬度，（开始经度，开始纬度|结束经度，结束纬度）")
    @TableField("location")
    private String location;

    @ApiModelProperty("创建时间（UTC）")
    @TableField("create_time")
    private Date createTime;
}
