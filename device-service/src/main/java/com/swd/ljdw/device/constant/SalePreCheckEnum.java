package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import lombok.Getter;

@Getter
public enum SalePreCheckEnum {

	/** 设备不在操作客户以及下级客户下 IMIE不存在 */
	IMEI_NO_EXIST(Integer.parseInt(ErrorTranslateCode.IMEI_NO_EXIST.getTransCode())),
	/** imei用户到期晚于平台到期 */
	OUT_SERVICE_TIME(100683),
	/** 重复项 */
	REPEAT(100682),
	/** imei不合法 */
	INVALID(100681),
	/** 已存在目标客户下 */
	TARGET_EXIST(100684),
	;


	private final Integer transCode;

	SalePreCheckEnum (Integer transCode) {
		this.transCode = transCode;
	}
}
