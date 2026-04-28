package com.swd.ljdw.device.entity.po;

import lombok.Data;

import java.io.Serializable;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
public class CarSaleDetail implements Serializable {
	private static final long serialVersionUID = 1L;


	private Long saleId;

	private String imei;

	private Integer machineTypeId;

	private String machineTypeName;
	/**
	 * 设备名称
	 */
	private String machineName;

	/**
	 * 原归属用户账号
	 */
	private String orginUserName;
	/**
	 * 原归属用户名称
	 */
	private String orginName;


}
