package com.swd.ljdw.device.entity.pojo.structure;

import io.swagger.annotations.ApiModel;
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
@ApiModel(value = "VideoCarGroupStructBo对象", description = "车辆分组信息")
public class VideoCarGroupStructBo implements Serializable {

    private static final long serialVersionUID = 5310669488743121263L;

    /**目标用户*/
//    @ApiModelProperty(value = "目标用户", example = "1")
//    private Long targetUserId;

    /**目标用户*/
    @ApiModelProperty(value = "目标部门", example = "1")
    private Long targetEntId;

    /**设备分组*/
    @ApiModelProperty(value = "设备分组", example = "[1,2,3]")
    private List<Long> groupIds;
    /**设备分组 String*/
    @ApiModelProperty(value = "设备分组 String", example = "1,2,3")
    private String carGroupIds;

    /**地图类型，默认百度*/
    @ApiModelProperty(value = "地图类型", example = "1")
    private Integer mapType;

    /**1 : 按设备名排序，默认: 按速度排*/
    @ApiModelProperty(value = "排序类型", example = "1")
    private Integer orderType;

    /**是否需要车辆及状态信息*/
    @ApiModelProperty(value = "是否需要车辆及状态信息", example = "true")
    private Boolean statusFlag;

    /**（指定的）车辆编号*/
    @ApiModelProperty(value = "车辆编号", example = "1")
    private Long carId;

    @ApiModelProperty(value = "用户类型", example = "1")
    private Integer userType;

    @ApiModelProperty(value = "用户ID", example = "1")
    private Long userId;

    /**是否展示 含下级的所有车辆信息 - 优先级最高*/
    @ApiModelProperty(value = "是否展示含下级的所有车辆信息", example = "true")
    private Boolean subFlag;

    /**可选择展示多少量下级的设备*/
    @ApiModelProperty(value = "可选择展示多少量下级的设备", example = "10")
    private Integer subCount;

    /**用户设备总量（含下级）*/
    @ApiModelProperty(value = "用户设备总量（含下级）", example = "100")
    private Integer allCount;

    /**数量限制*/
    @ApiModelProperty(value = "数量限制", example = "100")
    private Integer limitSize;

    @ApiModelProperty(value = "回调函数", example = "callback")
    private String callback;

    /**
     * 查询类型 1：查询全部(默认) 2：查询视频设备
     */
    @ApiModelProperty(value = "查询类型", example = "1")
    private Integer selectType = 1;
    /**
     * 根据设备名称或imei查询
     */
    @ApiModelProperty(value = "设备名称或imei查询", example = "设备1")
    private String name;
}
