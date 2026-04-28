/**
 * 
 */
package com.swd.ljdw.alarm.entity.dto.cache;

import java.io.Serializable;

/**
 *  @author gsb
 *
 * @date 2020年6月3日  
 */
public class CarOil implements Serializable{

    private static final long serialVersionUID = 1L;
	/**车辆id*/
	private Long carId;
	/**满箱油量*/
	private int fullCapacity;
	/** 最大电阻 */
	private int maxResistance;
	 /** 最小电阻 */
	private int minResistance;
	/** 空箱标准 */
	private int emptyRule;
	/**识别油箱 0为主油箱*/
	private int oilTankGrade;
	/**主油箱探测方式：0：电容式（默认）；1：超声波式 */
	private Integer detectMethod;
	public Long getCarId() {
		return carId;
	}
	public void setCarId(Long carId) {
		this.carId = carId;
	}
	public int getFullCapacity() {
		return fullCapacity;
	}
	public void setFullCapacity(int fullCapacity) {
		this.fullCapacity = fullCapacity;
	}
	public int getMaxResistance() {
		return maxResistance;
	}
	public void setMaxResistance(int maxResistance) {
		this.maxResistance = maxResistance;
	}
	public int getMinResistance() {
		return minResistance;
	}
	public void setMinResistance(int minResistance) {
		this.minResistance = minResistance;
	}
	public int getEmptyRule() {
		return emptyRule;
	}
	public void setEmptyRule(int emptyRule) {
		this.emptyRule = emptyRule;
	}
	public int getOilTankGrade() {
		return oilTankGrade;
	}
	public void setOilTankGrade(int oilTankGrade) {
		this.oilTankGrade = oilTankGrade;
	}

	public Integer getDetectMethod() {
		return detectMethod;
	}

	public void setDetectMethod(Integer detectMethod) {
		this.detectMethod = detectMethod;
	}

	@Override
	public String toString() {
		return "CarOil [carId=" + carId + ", fullCapacity=" + fullCapacity + ", maxResistance=" + maxResistance
				+ ", minResistance=" + minResistance + ", emptyRule=" + emptyRule + ", oilTankGrade=" + oilTankGrade
				+ ", detectMethod=" + detectMethod
				+ "]";
	}
	
	
	
}
