package com.swd.ljdw.api.pojo.location.position;

import java.io.Serializable;

/**
 * 总里程-超速-停留
 * 
 * @author saiuna
 * @date 2021-04-12 15:37:51
 */
public class PositionTotalArchiveDto implements Serializable {

	private static final long serialVersionUID = -656637663991839437L;
	/**
	 * 车辆编号
	 */
	private Long carId;
	/**
	 * imei
	 */
	private String imei;
	/**
	 * 总里程
	 */
	private Integer mileages;
	/**
	 * 总超速次数
	 */
	private Integer speeds;
	/**
	 * 总停留次数
	 */
	private Integer stops;
	/**
	 * 创建时间
	 */
	private String createTime;
	/**
	 * 更新时间
	 */
	private String updateTime;

	public PositionTotalArchiveDto() {
	}

	public PositionTotalArchiveDto(Long carId, String imei, Integer mileages, Integer speeds, Integer stops, String createTime, String updateTime) {
		this.carId = carId;
		this.imei = imei;
		this.mileages = mileages;
		this.speeds = speeds;
		this.stops = stops;
		this.createTime = createTime;
		this.updateTime = updateTime;
	}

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

	public Integer getMileages() {
		return mileages;
	}

	public void setMileages(Integer mileages) {
		this.mileages = mileages;
	}

	public Integer getSpeeds() {
		return speeds;
	}

	public void setSpeeds(Integer speeds) {
		this.speeds = speeds;
	}

	public Integer getStops() {
		return stops;
	}

	public void setStops(Integer stops) {
		this.stops = stops;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("PositionTotalArchive{");
		sb.append("carId=").append(carId);
		sb.append(", imei='").append(imei).append('\'');
		sb.append(", mileages=").append(mileages);
		sb.append(", speeds=").append(speeds);
		sb.append(", stops=").append(stops);
		sb.append(", createTime='").append(createTime).append('\'');
		sb.append(", updateTime='").append(updateTime).append('\'');
		sb.append('}');
		return sb.toString();
	}
}
