package com.swd.ljdw.location.entity.address;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 地址信息
 * @author: yanliang
 * @create: 2025-04-21 11:12
 **/
@Data
@Accessors(chain = true)
public class AddressPosition {

	/**
	 * 经度
	 */
	private Double lon;

	/**
	 * 纬度
	 */
	private Double lat;

	private String geoKey;

}
