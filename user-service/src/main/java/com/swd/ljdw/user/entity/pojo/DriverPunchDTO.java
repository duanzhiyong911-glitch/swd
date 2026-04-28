//package com.swd.ljdw.user.entity.pojo;
//
//import com.swd.ljdw.commons.pojo.CommonBaseReq;
//import io.swagger.annotations.ApiModel;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.util.List;
//
///**
// * @Description 司机打卡DTO
// * @Author ZCone
// * @Since 2023/6/21 15:52
// */
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@ApiModel("司机打卡DTO")
//public class DriverPunchDTO extends CommonBaseReq {
//
//    @ApiModelProperty("主键id")
//    private Long id;
//
//    @ApiModelProperty("司机id")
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
//    @ApiModelProperty("设备归属部门id")
//    private Long belongUserId;
//
//    @ApiModelProperty("设备归属昵称")
//    private String belongName;
//
//    @ApiModelProperty("是否包含下级：1.是 0.否")
//    private Integer isChild;
//
//    @ApiModelProperty("地图类型")
//    private Integer mapType;
//
//    @ApiModelProperty("组织ID")
//    private Long entId;
//
//    private List<Long> entIds;
//
//    private List<Long> carIds;
//}
