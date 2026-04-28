package com.swd.ljdw.general.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图片
 * 
 * @author Leon 2015-11-12 下午01:46:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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

}
