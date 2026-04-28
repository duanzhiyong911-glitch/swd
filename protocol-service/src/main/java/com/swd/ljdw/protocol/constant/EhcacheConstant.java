package com.swd.ljdw.protocol.constant;

public class EhcacheConstant {

	 public static final String EHCACHE_SHARP = "#";
	 
	 public static final String ALL_CACHE = "allCache";
	 public static final String PLATFORM_FLAG_CACHE = "platformFlagCache";

	 /** 默认时间随机系数，单位秒 */
	 public static final int DEFAULT_DELTA_FACTOR = 1;
	/** 在线状态时间随机系数，单位秒 */
	 public static final int ONLINE_DELTA_FACTOR = 10;

	 /** 在线状态空闲时间，单位秒 */
	 public static final int ONLINE_TIME_TO_IDLE = 2 * 60;
	 /** 在线状态最大存活时间，单位秒 */
	 public static final int ONLINE_TIME_TO_LIVE = 5 * 60;

}
