/**
 * 
 */
package com.swd.ljdw.api.pojo.location.mileage;

/**
 *  @author gsb
 *
 * @date 2020年4月9日  
 */
public class DataStatisticDto {
	
	/**总数*/
     private Integer count;
     /**总公里*/
     private Double totalMileage;
	/**总里程(米)*/
	private Long totalMileageMeter;
     /**总停留次数*/
     private Integer stops;
     /**总超速次数*/
     private Integer speeds;
     
     public DataStatisticDto() {
    	 super();
     }
     
	public DataStatisticDto(Integer count, Double totalMileage, Integer stops, Integer speeds) {
		super();
		this.count = count;
		this.totalMileage = totalMileage;
		this.stops = stops;
		this.speeds = speeds;
		this.totalMileageMeter = 0L;
	}

	public Long getTotalMileageMeter() {
		return totalMileageMeter;
	}

	public void setTotalMileageMeter(Long totalMileageMeter) {
		this.totalMileageMeter = totalMileageMeter;
	}

	public Integer getCount() {
		return count;
	}
	public void setCount(Integer count) {
		this.count = count;
	}
	public Double getTotalMileage() {
		return totalMileage;
	}
	public void setTotalMileage(Double totalMileage) {
		this.totalMileage = totalMileage;
	}
	public Integer getStops() {
		return stops;
	}
	public void setStops(Integer stops) {
		this.stops = stops;
	}
	public Integer getSpeeds() {
		return speeds;
	}
	public void setSpeeds(Integer speeds) {
		this.speeds = speeds;
	}
	@Override
	public String toString() {
		return "DataStatisticDto [count=" + count + ", totalMileage=" + totalMileage + ", stops=" + stops + ", speeds="
				+ speeds + "]";
	}
     
     
}
