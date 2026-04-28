package com.swd.ljdw.location.entity.dto.mileage;

public class CarMileageSta {
	private Long dayMileage;
	private Long monthMileage;
	private Integer threeDayOilVol;
	private Double hundredKmOilVol;

	public CarMileageSta() {
		
	}
	
	public CarMileageSta(Long dayMileage, Long monthMileage, Integer threeDayOilVol, Double oilConsumption) {
		this.dayMileage = dayMileage;
		this.monthMileage = monthMileage;
		this.threeDayOilVol = threeDayOilVol;
		this.hundredKmOilVol = oilConsumption;
	}

	public Long getDayMileage() {
		return dayMileage;
	}

	public void setDayMileage(Long dayMileage) {
		this.dayMileage = dayMileage;
	}

	public Long getMonthMileage() {
		return monthMileage;
	}

	public void setMonthMileage(Long monthMileage) {
		this.monthMileage = monthMileage;
	}

	public Integer getThreeDayOilVol() {
		return threeDayOilVol;
	}

	public void setThreeDayOilVol(Integer threeDayOilVol) {
		this.threeDayOilVol = threeDayOilVol;
	}

	public Double getHundredKmOilVol() {
		return hundredKmOilVol;
	}

	public void setHundredKmOilVol(Double hundredKmOilVol) {
		this.hundredKmOilVol = hundredKmOilVol;
	}

	@Override
	public String toString() {
		return "CarMileageSta [dayMileage=" + dayMileage + ", monthMileage=" + monthMileage + ", threeDayOilVol="
				+ threeDayOilVol + ", hundredKmOilVol=" + hundredKmOilVol + "]";
	}

}
