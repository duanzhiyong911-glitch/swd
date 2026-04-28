/**
 * 
 */
package com.swd.ljdw.location.entity.dto.third;

/**
 *  @author gsb
 *
 * @date 2020年3月23日  
 */
public class Coordinate {
	
	/**校验后的纬度*/
	private Double latc;
	/**校验后的经度*/
	private Double lonc;
	public Double getLatc() {
		return latc;
	}
	public void setLatc(Double latc) {
		this.latc = latc;
	}
	public Double getLonc() {
		return lonc;
	}
	public void setLonc(Double lonc) {
		this.lonc = lonc;
	}
	@Override
	public String toString() {
		return "Coordinate [latc=" + latc + ", lonc=" + lonc + "]";
	}
	
	

}
