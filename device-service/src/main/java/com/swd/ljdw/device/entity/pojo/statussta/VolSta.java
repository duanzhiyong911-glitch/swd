package com.swd.ljdw.device.entity.pojo.statussta;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 电压统计
 * @author Leon 
 * 2019年3月4日 下午7:03:46
 */
@ApiModel("电压统计响应实体")
public class VolSta {
	/** 车辆id */
	@ApiModelProperty("车辆id")
	private Long carId;
	/** 设备名称 */
	@ApiModelProperty("设备名称")
	private String machineName;
	/** 电压 */
	@ApiModelProperty("电压")
	private String vol;
	/** ACC状态 */
	@ApiModelProperty("ACC状态")
	private Boolean acc;
	/** 经度 */
	@ApiModelProperty("经度")
	private Double lon;
	/** 纬度 */
	@ApiModelProperty("纬度")
	private Double lat;
	/** 校准后经度 */
	@ApiModelProperty("校准后经度")
	private Double lonC;
	/** 校准后纬度 */
	@ApiModelProperty("校准后纬度")
	private Double latC;

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	public String getVol() {
		return vol;
	}

	public void setVol(String vol) {
		this.vol = vol;
	}

	public Boolean getAcc() {
		return acc;
	}

	public void setAcc(Boolean acc) {
		this.acc = acc;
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
	
	public Double getLonC() {
		return lonC;
	}

	public void setLonC(Double lonC) {
		this.lonC = lonC;
	}

	public Double getLatC() {
		return latC;
	}

	public void setLatC(Double latC) {
		this.latC = latC;
	}

	@Override
	public String toString() {
		return "VolSta [carId=" + carId + ", machineName=" + machineName + ", vol=" + vol + ", acc=" + acc + ", lon=" + lon + ", lat=" + lat + ", lonC=" + lonC + ", latC=" + latC + "]";
	}

}
