package com.swd.ljdw.location.entity.dto.position;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author: saiuna
 * @Date: 2020/9/17  18:51
 */
public class PositionTempVO {

    @ApiModelProperty("车辆id")
    private Long carId;
    /**
     * imei
     */
    @ApiModelProperty("imei")
    private String imei;
    /**
     * 最后交互时间
     */
    @ApiModelProperty("最后交互时间")
    private String dataDt;
    /**
     * 定位时间
     */
    @ApiModelProperty("定位时间")
    private String pointDt;
    /**
     * 定位方式
     */
    @ApiModelProperty("定位方式")
    private Integer pointType;
    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private Double lon;
    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private Double lat;
    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private Double lonc;
    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private Double latc;
    /**
     * 海拔高度
     */
    @ApiModelProperty("海拔高度")
    private Integer altitude;
    /**
     * 速度
     */
    @ApiModelProperty("速度")
    private Integer speed;
    /**
     * 方向
     */
    @ApiModelProperty("方向")
    private Integer dir;
    /**
     * 状态
     */
    @ApiModelProperty("状态")
    private String status;
    /**
     * 告警
     */
    @ApiModelProperty("告警")
    private String alarm;
    /**
     * 停止时间
     */
    @ApiModelProperty("停止时间")
    private Integer stopTime;
    /**
     * 是否是停车点
     */
    @ApiModelProperty("是否是停车点")
    private Boolean isStop = false;
    /**
     * 里程
     */
    @ApiModelProperty("里程")
    private Integer signalMile;
    /**
     * 累计里程
     */
    @ApiModelProperty("累计里程")
    private Integer mileage;
    /**
     * 电压v：毫伏
     */
    @ApiModelProperty("电压v：毫伏")
    private Integer voltage;
    /**
     * 电量百分比power
     */
    @ApiModelProperty("电量百分比power")
    private Integer power;
    /**
     * 温度 t：摄氏度
     */
    @ApiModelProperty("温度 t：摄氏度")
    private Integer temperature;

	/**
	 * 温度 t：摄氏度
	 */
    @ApiModelProperty("温度 t：摄氏度")
	private Integer temperature0;
	/**
	 * 温度 t：摄氏度
	 */
    @ApiModelProperty("温度 t：摄氏度")
	private Integer temperature1;
	/**
	 * 温度 t：摄氏度
	 */
    @ApiModelProperty("温度 t：摄氏度")
	private Integer temperature2;
	/**
	 * 温度 t：摄氏度
	 */
    @ApiModelProperty("温度 t：摄氏度")
	private Integer temperature3;

    /**
     * 主油箱油量百分比ob
     */
    @ApiModelProperty("主油箱油量百分比ob")
    private Integer oilPercent;
    /**
     * 主油箱剩余油量ov
     */
    @ApiModelProperty("主油箱剩余油量ov")
    private Integer oil;
    /**
     * 副油箱油量百分比ob1
     */
    @ApiModelProperty("副油箱油量百分比ob1")
    private Integer oil1Percent;
    /**
     * 副油箱剩余油量ov1
     */
    @ApiModelProperty("副油箱剩余油量ov1")
    private Integer oil1;
    /**
     * ACC状态s
     */
    @ApiModelProperty("ACC状态s")
    private Integer accStatus;
    /**
     * 状态时间st(GMT)
     */
    @ApiModelProperty("状态时间st(GMT)")
    private String statusTime;
    /**
     * 电阻值
     */
    @ApiModelProperty("电阻值")
    private Integer resistance;
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("统计")
    private Integer tempCount;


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

    public String getDataDt() {
        return dataDt;
    }

    public void setDataDt(String dataDt) {
        this.dataDt = dataDt;
    }

    public String getPointDt() {
        return pointDt;
    }

    public void setPointDt(String pointDt) {
        this.pointDt = pointDt;
    }

    public Integer getPointType() {
        return pointType;
    }

    public void setPointType(Integer pointType) {
        this.pointType = pointType;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLonc() {
        return lonc;
    }

    public void setLonc(Double lonc) {
        this.lonc = lonc;
    }

    public Double getLatc() {
        return latc;
    }

    public void setLatc(Double latc) {
        this.latc = latc;
    }

    public Integer getAltitude() {
        return altitude;
    }

    public void setAltitude(Integer altitude) {
        this.altitude = altitude;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public Integer getDir() {
        return dir;
    }

    public void setDir(Integer dir) {
        this.dir = dir;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAlarm() {
        return alarm;
    }

    public void setAlarm(String alarm) {
        this.alarm = alarm;
    }

    public Boolean getIsStop() {
        return isStop;
    }

    public void setIsStop(Boolean isStop) {
        this.isStop = isStop;
    }

    public Integer getStopTime() {
        return stopTime;
    }

    public Integer getSignalMile() {
        return signalMile;
    }

    public void setSignalMile(Integer signalMile) {
        this.signalMile = signalMile;
    }

    public Integer getMileage() {
        return mileage;
    }

    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }

    public void setStopTime(Integer stopTime) {
        this.stopTime = stopTime;
    }

    public Integer getVoltage() {
        return voltage;
    }

    public void setVoltage(Integer voltage) {
        this.voltage = voltage;
    }

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }

    public Integer getTemperature() {
        return temperature;
    }

    public void setTemperature(Integer temperature) {
        this.temperature = temperature;
    }

    public Integer getOilPercent() {
        return oilPercent;
    }

    public void setOilPercent(Integer oilPercent) {
        this.oilPercent = oilPercent;
    }

    public Integer getOil() {
        return oil;
    }

    public void setOil(Integer oil) {
        this.oil = oil;
    }

    public Integer getOil1Percent() {
        return oil1Percent;
    }

    public void setOil1Percent(Integer oil1Percent) {
        this.oil1Percent = oil1Percent;
    }

    public Integer getOil1() {
        return oil1;
    }

    public void setOil1(Integer oil1) {
        this.oil1 = oil1;
    }

    public Integer getAccStatus() {
        return accStatus;
    }

    public void setAccStatus(Integer accStatus) {
        this.accStatus = accStatus;
    }

    public String getStatusTime() {
        return statusTime;
    }

    public void setStatusTime(String statusTime) {
        this.statusTime = statusTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getResistance() {
        return resistance;
    }

    public void setResistance(Integer resistance) {
        this.resistance = resistance;
    }

	public Integer getTemperature0() {
		return temperature0;
	}

	public void setTemperature0(Integer temperature0) {
		this.temperature0 = temperature0;
	}

	public Integer getTemperature1() {
		return temperature1;
	}

	public void setTemperature1(Integer temperature1) {
		this.temperature1 = temperature1;
	}

    public Integer getTemperature2() {
        return temperature2;
    }

    public void setTemperature2(Integer temperature2) {
        this.temperature2 = temperature2;
    }

    public Integer getTemperature3() {
		return temperature3;
	}

	public void setTemperature3(Integer temperature3) {
		this.temperature3 = temperature3;
	}


    public Integer getTempCount() {
        return tempCount;
    }

    public void setTempCount(Integer tempCount) {
        this.tempCount = tempCount;
    }

    @Override
    public String toString() {
        return "PositionView [carId=" + carId + ", imei=" + imei + ", dataDt=" + dataDt + ", pointDt=" + pointDt
                + ", pointType=" + pointType + ", lon=" + lon + ", lat=" + lat + ", lonc=" + lonc + ", latc=" + latc
                + ", altitude=" + altitude + ", speed=" + speed + ", dir=" + dir + ", status=" + status + ", alarm="
                + alarm + ", stopTime=" + stopTime + ", isStop=" + isStop + ", signalMile=" + signalMile + ", mileage="
                + mileage + ", voltage=" + voltage + ", power=" + power + ", temperature=" + temperature
                + ", oilPercent=" + oilPercent + ", oil=" + oil + ", oil1Percent=" + oil1Percent + ", oil1=" + oil1
                + ", accStatus=" + accStatus + ", statusTime=" + statusTime + ", resistance=" + resistance + ", remark="
                + remark + "]";
    }


}
