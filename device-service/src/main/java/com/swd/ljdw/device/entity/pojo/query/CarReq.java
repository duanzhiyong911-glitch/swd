package com.swd.ljdw.device.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;

public class CarReq extends CommonBaseReq {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "设备IMEI号")
    private String imei;

    @ApiModelProperty(value = "目标用户id")
    private Long targetUserId;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "所属客户名")
    private String userName;


    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
