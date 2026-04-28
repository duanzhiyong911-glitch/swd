package com.swd.ljdw.protocol.pojo;

import java.util.Arrays;
import java.util.List;

/**
 * 语音
 * @author Leon 
 * 2018年5月23日 上午9:13:46
 */
public class Picture {
	/** 语音id */
	private String pictureId;
	/** imei */
	private String imei;
	/** 接收时间 */
	private String recTime;
	/** 状态 */
	private Integer state;
	/** 语音内容 */
	private byte[] pictureContent;
	
	private List<byte[]> pictureListContent;
	
	private Integer pictureSeqId;
	/**总包数*/
	private Integer packageCount;

	public String getPictureId() {
		return pictureId;
	}

	public void setPictureId(String pictureId) {
		this.pictureId = pictureId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getRecTime() {
		return recTime;
	}

	public void setRecTime(String recTime) {
		this.recTime = recTime;
	}

	public Integer getState() {
		return state;
	}

	public void setState(Integer state) {
		this.state = state;
	}

	public byte[] getPictureContent() {
		return pictureContent;
	}

	public void setPictureContent(byte[] pictureContent) {
		this.pictureContent = pictureContent;
	}

	public List<byte[]> getPictureListContent() {
		return pictureListContent;
	}

	public void setPictureListContent(List<byte[]> pictureListContent) {
		this.pictureListContent = pictureListContent;
	}

	public Integer getPictureSeqId() {
		return pictureSeqId;
	}

	public void setPictureSeqId(Integer pictureSeqId) {
		this.pictureSeqId = pictureSeqId;
	}

	public Integer getPackageCount() {
		return packageCount;
	}

	public void setPackageCount(Integer packageCount) {
		this.packageCount = packageCount;
	}

	@Override
	public String toString() {
		return "Picture{" +
				"pictureId='" + pictureId + '\'' +
				", imei='" + imei + '\'' +
				", recTime='" + recTime + '\'' +
				", state=" + state +
				", pictureContent=" + Arrays.toString(pictureContent) +
				", pictureListContent=" + pictureListContent +
				", pictureSeqId=" + pictureSeqId +
				", packageCount=" + packageCount +
				'}';
	}
}
