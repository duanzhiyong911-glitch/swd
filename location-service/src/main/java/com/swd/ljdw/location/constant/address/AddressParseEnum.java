package com.swd.ljdw.location.constant.address;

import lombok.Getter;

/**
 * @description: 地址解析信息
 * @author: yanliang
 * @create: 2025-04-21 11:45
 **/
@Getter
public enum AddressParseEnum {

	GOOGLE(2, "谷歌", "https://maps.googleapis.com/maps/api/geocode/json?latlng=%s,%s&key=%s"),

	PICK_POINT(5, "pick point", "https://api.pickpoint.io/v1/reverse/?key=%s&lat=%s&lon=%s");


	/**
	 * 平台类型code
	 */
	private int platformType;

	/**
	 * 平台格式化请求地址 %s占位符,填写参数使用String.format() 格式化url
	 */
	private String formatRequestUrl;

	/**
	 * api描述
	 */
	private String desc;

	AddressParseEnum (int platformType, String desc, String formatRequestUrl) {

		this.platformType     = platformType;
		this.formatRequestUrl = formatRequestUrl;
		this.desc             = desc;
	}

}
