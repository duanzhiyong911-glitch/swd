package com.swd.ljdw.general.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @description: 围栏超速详单导出报表表头
 * @author: yanliang
 * @create: 2025-04-30 16:28
 **/

@Getter
public enum FenceSpeedingAlarmDetailTableHeaders {


	/**
	 * 围栏超速详单
	 */
	FENCE_SPEEDING_ALARM_DETAILS(419),
	/**
	 * 统计时间
	 */
	STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
	/**
	 * 制表时间
	 */
	TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
	/**
	 * 序号
	 */
	NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
	/**
	 * 设备名称
	 */
	DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
	/**
	 * 客户
	 */
	CUSTOMER(30),
	/**
	 * 围栏名称
	 */
	FENCE_NAME(21),
	/**
	 * 报警类型
	 */
	ALARM_TYPE(50),

	/**
	 * 速度 km/h
	 */
	ALARM_SPEED(54),

	/**
	 * 限速 km/h
	 */
	SPEED_LIMIT(420),

	/**
	 * 定位时间
	 */
	GPS_TIME(20),
	/**
	 * 地址
	 */
	ADDRESS(TabelHeadersTranscodeConstant.ADDRESS);
	public static final List<Integer> TRANS_CODE_LIST;

	static {
		List<Integer> temp = new LinkedList<>();
		for (FenceSpeedingAlarmDetailTableHeaders value : FenceSpeedingAlarmDetailTableHeaders.values()) {
			temp.add(value.getTransCode());
		}
		TRANS_CODE_LIST = Collections.unmodifiableList(temp);
	}

	public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
	private final       Integer             transCode;

	FenceSpeedingAlarmDetailTableHeaders (Integer transCode) {

		this.transCode = transCode;
	}


}
