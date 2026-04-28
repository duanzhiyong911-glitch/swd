package com.swd.ljdw.alarm.entity.dto.req;


import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class DrivingBehaviorDto extends CommonBaseReq {

    @ApiModelProperty(value = "车辆Id")
    private Long carId;
    /**目标用户id*/
    @ApiModelProperty(value = "目标用户id，不填默认为当前用户")
    private Long targetUserId;

    /**多车辆carId集合， 优先级 2*/
    @ApiModelProperty(value = "车辆编号（多车辆carId集合）")
    private List<Long> carIds;

    /** 1 全部设备， 其他 否 */
    @ApiModelProperty(value = "1 全部设备， 其他 否")
    private Integer type;

    /**1: excel, 2: pdf*/
    @ApiModelProperty(value = "1: excel, 2: pdf")
    private Integer exportType;

    /**1： 含下级， 0 不含*/
    @ApiModelProperty(value = "1： 含下级， 0 不含")
    private Boolean subFlag;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "部门id")
    private long entId;
    @ApiModelProperty(value = "分组")
    private int groupId;
}

