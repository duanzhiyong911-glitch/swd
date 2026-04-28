package com.swd.ljdw.device.constant;

import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 平台信息
 * @author Leon
 * 2018年4月26日 下午4:03:20	
 */
@Slf4j
public class MaintainConstant {

	private static String carRemindInterval="";
	private static String carRemindOffsetMin="";
	private static Set<Integer> carRemindMsgIntervalSet = new HashSet<>(12);

	public static void init(String carRemindIntervalConfig,String carRemindOffsetMinConfig,String carRemindMsgIntervalConfig){
		carRemindInterval=carRemindIntervalConfig;
		carRemindOffsetMin=carRemindOffsetMinConfig;
		if (StringUtil.isNotBlank(carRemindMsgIntervalConfig)) {
			List<Integer> list = StringUtil.getIntegerList(carRemindMsgIntervalConfig);
			list.forEach(it -> carRemindMsgIntervalSet.add(it));
			log.info("---------加载到期提醒间隔success-----------数量 {}", carRemindMsgIntervalSet.size());
		}
	}

	
	/**
	 * 获取到期提醒的时间间隔
	 * @author: saiuna
	 * @Date: 2020/11/11  15:21
	 */
	public static List<Integer> getCarRemindInterval() {
		return StringUtil.getIntegerList(carRemindInterval);
	}
	
	public static Integer getCarRemindOffsetMin() {
		return Integer.valueOf(carRemindOffsetMin);
	}

	/**
	 * 是否符合指定的到期提醒日子
	 * @author saiuna
	 * @Date: 2021/5/25  14:13
	 */
	public static boolean isRemindMsgDay(Integer diffDay) {
		return carRemindMsgIntervalSet.contains(diffDay);
	}

	/**
	 * 里程保养---提醒状态  1：首次达到100km， 2： 达到指定里程， 3：邮箱设定前3天，4到达邮箱指定日期
	 * @author saiuna
	 * @Date: 2021/4/21  17:08
	 */
	public enum MileageMaintenanceEnum {
		/**
		 * 首次达到100km
		 */
		PRE_100_KM(1, "首次达到100km"),
		/**
		 * 达到指定里程
		 */
		ARRIVAL_MILEAGE(2, "达到指定里程"),
		/**
		 * 邮箱设定前3天
		 */
		PRE_3_DAY(3, "邮箱设定前3天"),
		/**
		 * 到达邮箱指定日期
		 */
		TIME_UP(4, "到达邮箱指定日期");


		private int code;
		private String msg;

		MileageMaintenanceEnum(int code, String msg) {
			this.code = code;
			this.msg = msg;
		}

		public int getCode() {
			return code;
		}

		public String getMsg() {
			return msg;
		}
	}
}
