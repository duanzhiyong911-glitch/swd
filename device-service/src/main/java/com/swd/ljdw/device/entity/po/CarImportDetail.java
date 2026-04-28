package com.swd.ljdw.device.entity.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 *
 * 
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarImportDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long importId;

	private String imei;

	private Integer machineTypeId;

	private String machineTypeName;

	private String machineName;
}
