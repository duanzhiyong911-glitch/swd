package com.swd.ljdw.user.entity.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Description 司机打卡统计VO
 * @Author ZCone
 * @Since 2023/6/22 0:28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverPunchStaVO {

    @ApiModelProperty("主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty("司机id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long driverId;

    @ApiModelProperty("司机名称")
    private String driverName;

    @ApiModelProperty("司机卡号")
    private String cardNumber;

    @ApiModelProperty("设备id")
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("设备归属部门id")
    private Long deptId;

    @ApiModelProperty("设备归属部门昵称")
    private String belongName;

    @ApiModelProperty("打卡方式：0.系统匹配 1.设备")
    private Integer punchMethod;

    @ApiModelProperty("打卡状态：0.系统匹配 1.正常打卡")
    private Integer punchStatus;

    @ApiModelProperty("打卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date punchTime;

    @ApiModelProperty("打卡经度")
    private Double punchLon;

    @ApiModelProperty("打卡校准经度")
    private Double punchLonc;

    @ApiModelProperty("打卡纬度")
    private Double punchLat;

    @ApiModelProperty("打卡校准纬度")
    private Double punchLatc;

    @ApiModelProperty("退卡方式：0.系统匹配 1.设备")
    private Integer withdrawalMethod;

    @ApiModelProperty("退卡状态：0.系统匹配 1.正常打卡")
    private Integer withdrawalStatus;

    @ApiModelProperty("退卡时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date withdrawalTime;

    @ApiModelProperty("退卡经度")
    private Double withdrawalLon;

    @ApiModelProperty("退卡校准经度")
    private Double withdrawalLonc;

    @ApiModelProperty("退卡纬度")
    private Double withdrawalLat;

    @ApiModelProperty("退卡校准纬度")
    private Double withdrawalLatc;

    @ApiModelProperty("持续时长，单位：s")
    private Integer duration;

    @ApiModelProperty("行驶里程，单位：km")
    private Double mileage;

}
