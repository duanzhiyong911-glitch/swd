package com.swd.ljdw.general.entity.pojo;

import java.util.Date;
import java.util.List;

/**
 * 设备告警
 * @author Leon 
 * 2017年10月25日 下午7:43:43
 */
public class MachineAlarm {
	/** 车辆id */
	private Long carId;
	/** 告警类型 */
	private Integer alarmType;
	/** 告警时间 */
	private Date alarmTime;
	/** 定位时间 */
	private Date pointTime;
	/** 速度 */
	private Integer speed;
	/** 方向 */
	private Integer dir;
	/** 定位方式 */
	private Integer pointType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/**校验经度*/
	private Double lonc;
	/**校验纬度*/
	private Double latc;
	/** 备注 */
	private String remark;

	/**所属用户*/
	private String userName;

	/** 附件批次id */
	private String attachmentBatchId;

	private List<Attachment> attachmentList;

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}

	public Integer getAlarmType() {
		return alarmType;
	}

	public void setAlarmType(Integer alarmType) {
		this.alarmType = alarmType;
	}

	public Date getAlarmTime() {
		return alarmTime;
	}

	public void setAlarmTime(Date alarmTime) {
		this.alarmTime = alarmTime;
	}

	public Date getPointTime() {
		return pointTime;
	}

	public void setPointTime(Date pointTime) {
		this.pointTime = pointTime;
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

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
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

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getAttachmentBatchId() {
		return attachmentBatchId;
	}

	public void setAttachmentBatchId(String attachmentBatchId) {
		this.attachmentBatchId = attachmentBatchId;
	}

	public List<Attachment> getAttachmentList() {
		return attachmentList;
	}

	public void setAttachmentList(List<Attachment> attachmentList) {
		this.attachmentList = attachmentList;
	}

	@Override
	public String toString() {
		return "MachineAlarm{" +
				"carId=" + carId +
				", alarmType=" + alarmType +
				", alarmTime='" + alarmTime + '\'' +
				", pointTime='" + pointTime + '\'' +
				", speed=" + speed +
				", dir=" + dir +
				", pointType=" + pointType +
				", lon=" + lon +
				", lat=" + lat +
				", lonc=" + lonc +
				", latc=" + latc +
				", remark='" + remark + '\'' +
				", userName='" + userName + '\'' +
				", attachmentBatchId='" + attachmentBatchId + '\'' +
				", attachmentList=" + attachmentList +
				'}';
	}
}
