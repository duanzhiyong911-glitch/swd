package com.swd.ljdw.api.pojo.general;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 设备图片信息
 * @author: yanliang
 * @create: 2026-01-21 15:36
 **/
@Data
@Accessors (chain = true)
public class DeviceImageDTO {

	/**
	 * 图片id
	 */
	private String imageId;

	/**
	 * 图片url 全路径
	 */
	private String imageUrl;

}
