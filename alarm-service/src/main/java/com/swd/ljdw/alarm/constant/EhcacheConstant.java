package com.swd.ljdw.alarm.constant;

public class EhcacheConstant {

	public static final String PUSH_SETTING_CACHE = "pushSettingCache";
	public static final int PUSH_SETTING_TIME_TO_IDLE_SECONDS = 60;
	public static final int PUSH_SETTING_TIME_TO_LIVE_SECONDS = 5 * 60;
	/** 提供作为数据不存在的缓存占位符 */
	public static final Object ABSENT = new Object();

	 public static final String EHCACHE_SHARP = "#";
	 
	 public static final String ALARM_CACHE = "alarm";
	 
	 public static final String LOCK_CACHE = "lockCache";
}
