package com.swd.ljdw.device.handler;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 手动执行定时任务工厂
 * @author: yanliang
 * @create: 2025-05-23 15:48
 **/

@Slf4j
public class ManuallyJobFactory {

	private ManuallyJobFactory () {

	}

	private static final Map<Integer, ManuallyJobHandler> MANUALLY_JOB_MAP = new HashMap<>();


	/**
	 * 注册需要手动执行的定时job
	 * @param jobType 定义的job类型 参考枚举ManuallyJobType
	 * @param job 定时任务
	 */
	public static void registerManuallyJob (Integer jobType, ManuallyJobHandler job) {

		MANUALLY_JOB_MAP.putIfAbsent(jobType, job);
	}

	/**
	 * 根据定义的定时器类型 执行对应类型的定时器
	 * @param jobType 手动执行的定时器类型 参考枚举ManuallyJobType
	 */
	public static void manuallyExecuteJob (Integer jobType, String extendField) {

		ManuallyJobHandler manuallyJobHandler = MANUALLY_JOB_MAP.get(jobType);
		if (Objects.isNull(manuallyJobHandler)) {
			log.info("mau数据统计 手动执行的定时器不存在！！ jobType:{}", jobType);
			return;
		}
		//触发执行
		manuallyJobHandler.manuallyTrigger(extendField);
	}

}
