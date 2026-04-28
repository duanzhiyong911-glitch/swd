package com.swd.ljdw.location.entity.dto.business;

import com.swd.ljdw.location.entity.dto.third.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

/**
 * 统计报表业务请求参数
 * @author saiuna
 * @Date: 2021/4/14  10:40
 */
public class StaBussinessReq extends CommonBaseReq {
    @ApiModelProperty(value = "目标用户id")
    private Long targetUserId;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlag;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "用户所在时区")
    private Integer timeZoneSecond;


    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public Boolean getSubFlag() {
        return subFlag;
    }

    public void setSubFlag(Boolean subFlag) {
        this.subFlag = subFlag;
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public Integer getMapType() {
        return mapType;
    }

    public void setMapType(Integer mapType) {
        this.mapType = mapType;
    }

    public Integer getTimeZoneSecond() {
        return timeZoneSecond;
    }

    public void setTimeZoneSecond(Integer timeZoneSecond) {
        this.timeZoneSecond = timeZoneSecond;
    }
}
