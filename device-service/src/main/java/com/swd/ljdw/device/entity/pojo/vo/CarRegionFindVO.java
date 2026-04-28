package com.swd.ljdw.device.entity.pojo.vo;


import com.swd.ljdw.device.entity.dto.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CarRegionFindVO extends BaseReq {

    /** 经纬度 */
    @ApiModelProperty(value = "经纬度")
    private String points;
    /**设备分组*/
    @ApiModelProperty(value = "设备分组")
    private List<Long> groupIds;
    /**地图类型，默认百度*/
    @ApiModelProperty(value = "地图类型，默认百度")
    private Integer mapType;
    /**用户设备总量（含下级）*/
    @ApiModelProperty(value = "用户设备总量（含下级）")
    private Integer allCount;
    /**目标用户*/
    @ApiModelProperty(value = "目标用户")
    private Long targetUserId;
    @ApiModelProperty(value = "用户类型")
    private Integer userType;
    @ApiModelProperty(value = "用户id")
    private Long userId;
    /** 是否包含下级 1 包含， 0 不包含*/
    @ApiModelProperty(value = "是否包含下级 1 包含， 0 不包含")
    private Boolean subFlag = false;
    @ApiModelProperty(value = "组织ID")
    private Long entId;


}
