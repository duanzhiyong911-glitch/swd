package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 抓拍中心
 * @author ljy
 */
@Data
public class Attachment implements Serializable {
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
	/** 图片地址 */
	private String url;
	/** 备注 */
	private String remark;
	/** 更新时间 */
	private String updateTime;
	/** 创建时间 */
	private String createTime;
}
