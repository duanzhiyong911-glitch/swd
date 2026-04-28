package com.swd.ljdw.user.entity.pojo.query;


import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

public class DrivingBehaviorReq extends CommonBaseReq {

    @ApiModelProperty(value = "车辆Id")
    private Long carId;
    /**目标用户id*/
    @ApiModelProperty(value = "目标用户id，不填默认为当前用户")
    private Long targetUserId;

    /**多车辆， 以逗号隔开， 优先级 2*/
    @ApiModelProperty(value = "车辆编号（多辆车之间用,隔开）")
    private String carIds;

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



    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getCarIds() {
        return carIds;
    }

    public void setCarIds(String carIds) {
        this.carIds = carIds;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getExportType() {
        return exportType;
    }

    public void setExportType(Integer exportType) {
        this.exportType = exportType;
    }

    public Boolean getSubFlag() {
        return subFlag;
    }

    public void setSubFlag(Boolean subFlag) {
        this.subFlag = subFlag;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    @Override
    public String toString() {
        return "DrivingBehaviorReq{" +
                "carId=" + carId +
                ", targetUserId='" + targetUserId + '\'' +
                ", carIds='" + carIds + '\'' +
                ", type=" + type +
                ", exportType=" + exportType +
                ", subFlag=" + subFlag +
                ", imei='" + imei + '\'' +
                '}';
    }
}

