package com.swd.ljdw.user.entity.pojo;

/**
 * 图片
 * 
 * @author Leon 2015-11-12 下午01:46:39
 */
public class Image {
	/* 图片id */
	private String imageId;
	/* 图片类型 */
	private String imageType;
	/* 创建时间 */
	private String createTime;
	/* 图片内容 */
	private byte[] imageContent;
	/* oss 的url */
	private String url;

	private Integer ossType;

	public String getImageId() {
		return imageId;
	}

	public void setImageId(String imageId) {
		this.imageId = imageId;
	}

	public String getImageType() {
		return imageType;
	}

	public void setImageType(String imageType) {
		this.imageType = imageType;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public byte[] getImageContent() {
		return imageContent;
	}

	public void setImageContent(byte[] imageContent) {
		this.imageContent = imageContent;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Integer getOssType() {
		return ossType;
	}

	public void setOssType(Integer ossType) {
		this.ossType = ossType;
	}
}
