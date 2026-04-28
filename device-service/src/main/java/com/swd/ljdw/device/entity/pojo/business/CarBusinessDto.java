package com.swd.ljdw.device.entity.pojo.business;

public class CarBusinessDto {
    /** 车辆id */
    private Long carId;
    /** 用户id */
    private Long userId;
    /**用户昵称*/
    private String name;
    /** 设备类型 */
    private Integer machineType;
    /** imei */
    private String imei;

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getMachineType() {
        return machineType;
    }

    public void setMachineType(Integer machineType) {
        this.machineType = machineType;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }
}
