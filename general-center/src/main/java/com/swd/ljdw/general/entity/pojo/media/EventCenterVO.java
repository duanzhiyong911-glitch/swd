package com.swd.ljdw.general.entity.pojo.media;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ljy
 */
@Data
public class EventCenterVO extends CommonBaseReq {

    /**
     * 目标用户id
     */
    @ApiModelProperty(value = "目标用户Id")
    private Long targetUserId;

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

    private Integer userType;
}

