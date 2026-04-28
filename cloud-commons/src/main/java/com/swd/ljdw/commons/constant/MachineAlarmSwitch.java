package com.swd.ljdw.commons.constant;

/**
 * 车辆告警开关
 * @author Leon
 * 2017年11月22日 下午2:01:32
 */
public class MachineAlarmSwitch {
	
	//单车告警总开关
	public static Integer CAR_ALARM_ALL = 0;
	/**超速告警*/
	public static Integer CAR_ALARM_OVERSPEED = 1;
	//ACC打火告警
	public static Integer CAR_ALARM_ACC_OPEN = 3;
	//ACC熄火告警
	public static Integer CAR_ALARM_ACC_CLOSE = 4;

	//温度开关
	public static Integer CAR_TEMPERATURE_OPEN = 5;

	//低温告警
	public static Integer CAR_LOW_TEMPERATURE = 6;

	//高温告警
	public static Integer CAR_HIGH_TEMPERATURE = 7;

	//自定义的静止速度阈值
	public static Integer CAR_STATIC_SPEED_VALVE = 8;

	/** 自定义的疲劳驾驶开关 */
	public static Integer CAR_ACC_TIMEOUT = 10;

	/** 路径规划偏离报警 */
	public static final Integer ALARM_SWITCH_OUTSIDE_THE_PATH = 11;

	/** 路径规划超速报警 */
	public static final Integer ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED = 12;

	/** 外电断电告警 */
	public static Integer CAR_ALARM_BATTERY_BREAK = 13;
	/** 油量变化告警 */
	public static final Integer ALARM_SWITCH_OIL_CHANGE = 16;

	/** 怠速报警开关*/
	public static final Integer IDLE_ALARM = 20;
	
	/** 低压报警开关 */
	public static final Integer ALARM_SWITCH_LOW_VOLTAGE = 24;

	/** 子标签温度报警总开关 */
	public static final Integer ALARM_SWITCH_LABEL_TEMPERATURE = 26;

	/**
	 * 受限驾驶报警开关
	 */
	public static final Integer DRIVE_LIMITATION_ALARM = 101;
	/** 低油报警开关 */
	public static final Integer INSUFFICIENT_FUEL_ALERT = 121;
}
