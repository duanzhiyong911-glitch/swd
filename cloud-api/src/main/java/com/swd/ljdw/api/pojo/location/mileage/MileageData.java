/**
 * 
 */
package com.swd.ljdw.api.pojo.location.mileage;

import io.swagger.annotations.ApiModelProperty;

/**
 *  @author gsb
 *
 * @date 2020年4月9日  
 */
public class MileageData {
	
	/*总超速次数*/
	@ApiModelProperty(value = "总超速次数")
	private Integer overSpeeds;
	/**总油耗*/
	@ApiModelProperty(value = "总油耗")
	private Double fuelConsumptionSum;
	/**总停留次数*/
	@ApiModelProperty(value = "总停留次数")
	private Integer stops;
	/**总公里*/
	@ApiModelProperty(value = "总公里")
	private Double totalMileage;

	@ApiModelProperty(value = "总里程计")
	private Double totalMileageMeter;

	public Double getTotalMileageMeter() {
		return totalMileageMeter;
	}

	public void setTotalMileageMeter(Double totalMileageMeter) {
		this.totalMileageMeter = totalMileageMeter;
	}
	
	public MileageData() {
		super();
	}
	
	public MileageData(Integer overSpeeds, Double fuelConsumptionSum, Integer stops, Double totalMileage) {
		super();
		this.overSpeeds = overSpeeds;
		this.fuelConsumptionSum = fuelConsumptionSum;
		this.stops = stops;
		this.totalMileage = totalMileage;
	}

	public Integer getOverSpeeds() {
		return overSpeeds;
	}

	public void setOverSpeeds(Integer overSpeeds) {
		this.overSpeeds = overSpeeds;
	}

	public Double getFuelConsumptionSum() {
		return fuelConsumptionSum;
	}

	public void setFuelConsumptionSum(Double fuelConsumptionSum) {
		this.fuelConsumptionSum = fuelConsumptionSum;
	}

	public Integer getStops() {
		return stops;
	}

	public void setStops(Integer stops) {
		this.stops = stops;
	}

	public Double getTotalMileage() {
		return totalMileage;
	}

	public void setTotalMileage(Double totalMileage) {
		this.totalMileage = totalMileage;
	}

	@Override
	public String toString() {
		return "MileageData [overSpeeds=" + overSpeeds + ", fuelConsumptionSum=" + fuelConsumptionSum + ", stops="
				+ stops + ", totalMileage=" + totalMileage + "]";
	}
	
	

}
