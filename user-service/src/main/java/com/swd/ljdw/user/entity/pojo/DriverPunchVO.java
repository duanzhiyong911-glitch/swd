//package com.swd.ljdw.user.entity.pojo;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import com.fasterxml.jackson.databind.annotation.JsonSerialize;
//import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.util.Date;
//
///**
// * @Description 司机打卡VO
// * @Author ZCone
// * @Since 2023/6/21 15:52
// */
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class DriverPunchVO {
//
//    @ApiModelProperty("主键id")
//    @JsonSerialize(using = ToStringSerializer.class)
//    private Long id;
//
//    @ApiModelProperty("司机id")
//    @JsonSerialize(using = ToStringSerializer.class)
//    private Long driverId;
//
//    @ApiModelProperty("司机名称")
//    private String driverName;
//
//    @ApiModelProperty("司机卡号")
//    private String cardNumber;
//
//    @ApiModelProperty("设备id")
//    private Long carId;
//
//    @ApiModelProperty("设备名称")
//    private String machineName;
//
//    @ApiModelProperty("设备归属用户id")
//    private Long belongUserId;
//
//    @ApiModelProperty("设备归属昵称")
//    private String belongName;
//
//    @ApiModelProperty("打卡类型：1.打卡 2.退卡")
//    private Integer punchType;
//
//    @ApiModelProperty("打卡方式：0.系统匹配 1.设备")
//    private Integer punchMethod;
//
//    @ApiModelProperty("打卡状态：0.系统匹配 1.正常打卡")
//    private Integer punchStatus;
//
//    @ApiModelProperty("打卡时间")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    private Date punchTime;
//
//    @ApiModelProperty("打卡经度")
//    private Double punchLon;
//
//    @ApiModelProperty("打卡校准经度")
//    private Double punchLonc;
//
//    @ApiModelProperty("打卡纬度")
//    private Double punchLat;
//
//    @ApiModelProperty("打卡校准纬度")
//    private Double punchLatc;
//
//    @ApiModelProperty("创建时间，UTC")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    private Date createTime;
//
//    @ApiModelProperty("更新时间，UTC")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
//    private Date updateTime;
//
//}
