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
@TableName("tcar_speed_mileage_archive")
@ApiModel(value = "CarSpeedMileageArchive对象", description = "")
public class CarSpeedMileageArchive implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("统计类型(0：0-40，1：40-60，2：60-80，3：80+)")
    @TableField("type")
    private Integer type;

    @ApiModelProperty("开始时间（UTC）")
    @TableField("start_time")
    private Date startTime;

    @ApiModelProperty("结束时间（UTC）")
    @TableField("end_time")
    private Date endTime;

    @ApiModelProperty("imei号")
    @TableField("imei")
    private String imei;

    @ApiModelProperty("车辆id")
    @TableField("carId")
    private Long carId;

    @ApiModelProperty("里程")
    @TableField("mileage")
    private String mileage;

    @ApiModelProperty("创建时间（UTC）")
    @TableField("create_time")
    private Date createTime;
}
