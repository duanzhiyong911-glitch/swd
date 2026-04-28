package com.swd.ljdw.api.pojo.multimedia;

import java.io.Serializable;

/**
 * 抓拍中心
 * @author ljy
 */
public class RemoteAttachmentDto implements Serializable{
	/** id */
	private String Id;
	/** 车辆id */
	private String attachmentBatchId;
	/** 照片名称 */
	private String pictureName;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;
	/**
	 * 经度
	 */
	private Double lonc;
	/**
	 * 纬度
	 */
	private Double latc;
	/** 图片地址 */
	private String url;
	/** 备注 */
	private String remark;
	/** 更新时间 */
	private String updateTime;
	/** 创建时间 */
	private String createTime;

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

	public String getId() {
		return Id;
	}

	public void setId(String id) {
		Id = id;
	}

	public String getAttachmentBatchId() {
		return attachmentBatchId;
	}

	public void setAttachmentBatchId(String attachmentBatchId) {
		this.attachmentBatchId = attachmentBatchId;
	}

	public String getPictureName() {
		return pictureName;
	}

	public void setPictureName(String pictureName) {
		this.pictureName = pictureName;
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

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	@Override
	public String toString() {
		return "Attachment{" +
				"Id='" + Id + '\'' +
				", attachmentBatchId='" + attachmentBatchId + '\'' +
				", pictureName='" + pictureName + '\'' +
				", lon=" + lon +
				", lat=" + lat +
				", url='" + url + '\'' +
				", remark='" + remark + '\'' +
				", updateTime=" + updateTime +
				", createTime=" + createTime +
				'}';
	}

}
