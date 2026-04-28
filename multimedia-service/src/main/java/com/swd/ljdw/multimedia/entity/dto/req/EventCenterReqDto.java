package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author ljy
 */
@Data
public class EventCenterReqDto extends CommonBaseReqDto {


    /**
     * 目标对象id
     */
    @ApiModelProperty(value = "目标对象Id")
    private Long targetUserId;
    /**
     * 目标对象id
     */
    @ApiModelProperty(value = "目标对象Id")
    private Long targetObjectId;
    /**
     * 对象类型
     */
    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人")
    private Integer objectType;
    /**
     * 事件
     */
    @ApiModelProperty(value = "事件类型")
    private String alarmType;

    /**
     * 车辆ID
     */
    @ApiModelProperty(value = "车辆ID")
    private String carId;

    /**
     * 是否包含下级
     */
    @ApiModelProperty(value = "是否包含下级", required = true)
    private Boolean subFlag ;
    
    private String carIds;
    // 版本id
    private List<Long> versionIds;
    // 查询ent的父链路
    private String parentLink;
    // 查询的entId
    private Long entId;
}

