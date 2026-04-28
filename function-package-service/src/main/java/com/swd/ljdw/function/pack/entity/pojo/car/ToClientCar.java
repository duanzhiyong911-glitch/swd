package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-车辆实体
 * @Author ZCone
 * @Since 2022/11/11 10:36
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCar {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "设备类型")
    private Integer machineType;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "车辆类型")
    private Integer carType;

    @ApiModelProperty(value = "车牌号")
    private String carNO;

//    @ApiModelProperty(value = "密码")
//    @JSONField(serialize = false)
//    private String password;

    @ApiModelProperty(value = "sim卡号")
    private String simNO;

    @ApiModelProperty(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "激活时间", example = "yyyy-MM-dd UTC+8")
    private String activeTime;

    @ApiModelProperty(value = "添加时间", example = "yyyy-MM-dd UTC+8")
    private String joinTime;

    @ApiModelProperty(value = "更新时间", example = "yyyy-MM-dd UTC+8")
    private String updateTime;

    @ApiModelProperty(value = "用户服务时间", example = "yyyy-MM-dd UTC+8")
    private String serviceTime;

    @ApiModelProperty(value = "原用户服务时间", example = "yyyy-MM-dd UTC+8")
    private String serviceTimeOrigin;

    @ApiModelProperty(value = "原平台服务时间", example = "yyyy-MM-dd UTC+8")
    private String platformTime;

    @ApiModelProperty(value = "服务状态：1.服务激活（付费） 2.服务未激活（未付费）")
    private Integer serviceStatus;

    @Deprecated
    private Integer serviceType;

    @ApiModelProperty(value = "C端服务到期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;

    @ApiModelProperty(value = "是否到期：1.是 0.否")
    private Integer expired;

    @ApiModelProperty(value = "C端用户id")
    private Long toClientUserId;

    @ApiModelProperty(value = "C端用户名称")
    private String toClientUserName;

    @ApiModelProperty(value = "是否是无线")
    private Boolean wireless;

}
