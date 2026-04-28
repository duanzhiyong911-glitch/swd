package com.swd.ljdw.device.entity.pojo.vo;

public class PositionBatchVo {
    private Long carId;
    /** imei */
    private String imei;
    /**所属客户*/
    private String name;
    /** 累计里程 */
    private Integer mileage;
    /** 设备名称 */
    private String machineName;
    /** 超速次数 */
    private Integer overSpeedCount;
    /** 停车次数 */
    private Integer stopCount;

    private String startTime;

    private String endTime;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getMileage() {
        return mileage;
    }

    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        this.machineName = machineName;
    }

    public Integer getOverSpeedCount() {
        return overSpeedCount;
    }

    public void setOverSpeedCount(Integer overSpeedCount) {
        this.overSpeedCount = overSpeedCount;
    }

    public Integer getStopCount() {
        return stopCount;
    }

    public void setStopCount(Integer stopCount) {
        this.stopCount = stopCount;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    @Override
    public String toString() {
        return "PositionBatchReq{" +
                "carId=" + carId +
                ", imei='" + imei + '\'' +
                ", name='" + name + '\'' +
                ", mileage=" + mileage +
                ", machineName='" + machineName + '\'' +
                ", overSpeedCount=" + overSpeedCount +
                ", stopCount=" + stopCount +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                '}';
    }
}
