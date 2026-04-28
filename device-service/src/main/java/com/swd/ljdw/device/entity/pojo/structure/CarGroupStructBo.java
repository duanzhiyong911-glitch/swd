package com.swd.ljdw.device.entity.pojo.structure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 车辆分组
 * @author saiuna
 * @Date: 2021/3/8  11:10
 */
@Data
public class CarGroupStructBo implements Serializable {

    private static final long serialVersionUID = 5310669488743121263L;

    @ApiModelProperty(value = "目标用户")
    private Long targetUserId;

    @ApiModelProperty(value = "设备分组")
    private List<Integer> groupIds;

    @ApiModelProperty(value = "设备分组 String")
    private String carGroupIds;

    @ApiModelProperty(value = "地图类型，默认百度")
    private Integer mapType;

    @ApiModelProperty(value = "排序类型：1 按设备名排序， 默认0 按速度排")
    private Integer orderType;

    @ApiModelProperty(value = "是否需要车辆及状态信息")
    private Boolean statusFlag;

    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "是否展示含下级的所有车辆信息")
    private Boolean subFlag;

    @ApiModelProperty(value = "可选择展示多少量下级的设备")
    private Integer subCount;

    @ApiModelProperty(value = "用户设备总量（含下级）")
    private Integer allCount;

    @ApiModelProperty(value = "数量限制")
    private Integer limitSize;

    @ApiModelProperty(value = "回调")
    private String callback;

    @ApiModelProperty(value = "对象ID（组织/部门）")
    private Long objectId;

    @ApiModelProperty(value = "对象类型（1：组织 2：部门 3：个人）")
    private Integer objectType;


}
