package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 司机打卡
 * @Author ZCone
 * @Since 2023/6/21 15:51
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value="driver_punch")
public class DriverPunch {

    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty("司机id")
    @TableField("driverId")
    private Long driverId;

    @ApiModelProperty("司机名称")
    @TableField("driverName")
    private String driverName;

    @ApiModelProperty("司机卡号")
    @TableField("cardNumber")
    private String cardNumber;

    @ApiModelProperty("设备id")
    @TableField("carId")
    private Long carId;

    @ApiModelProperty("设备名称")
    @TableField("machineName")
    private String machineName;

    @ApiModelProperty("设备归属部门id")
    @TableField("entId")
    private Long entId;

    @ApiModelProperty("设备归属部门昵称")
    @TableField("belongName")
    private String belongName;

    @ApiModelProperty("打卡方式：0.系统匹配 1.设备")
    @TableField("punchMethod")
    private Integer punchMethod;

    @ApiModelProperty("打卡状态：0.系统匹配 1.正常打卡")
    @TableField("punchStatus")
    private Integer punchStatus;

    @ApiModelProperty("打卡时间")
    @TableField("punchTime")
    private Date punchTime;

    @ApiModelProperty("打卡经度")
    @TableField("punchLon")
    private Double punchLon;

    @ApiModelProperty("打卡纬度")
    @TableField("punchLat")
    private Double punchLat;

    @ApiModelProperty("打卡定位是否为复用定位")
    @TableField("punchReusePos")
    private Integer punchReusePos;

    @ApiModelProperty("退卡方式：0.系统匹配 1.设备")
    @TableField("withdrawalMethod")
    private Integer withdrawalMethod;

    @ApiModelProperty("退卡状态：0.系统匹配")
    @TableField("withdrawalStatus")
    private Integer withdrawalStatus;

    @ApiModelProperty("退卡时间")
    @TableField("withdrawalTime")
    private Date withdrawalTime;

    @ApiModelProperty("退卡经度")
    @TableField("withdrawalLon")
    private Double withdrawalLon;

    @ApiModelProperty("退卡纬度")
    @TableField("withdrawalLat")
    private Double withdrawalLat;

    @ApiModelProperty("退卡定位是否为复用定位")
    @TableField("withdrawalReusePos")
    private Integer withdrawalReusePos;

    @ApiModelProperty("创建时间，UTC")
    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间，UTC")
    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
