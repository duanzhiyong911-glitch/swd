/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.common;

import java.util.HashMap;
import java.util.Map;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

/**
 *  @author gsb
 *
 * @date 2020年4月2日  
 */
public class PacketAlarm {
	
	/**
	 * 0x00：正常          0x09 位移报警
	 * 0x01：SOS 求救  0x0C 开机报警
	 * 0x02：断电报警   0x0D GPS 第一次定位报警
	 * 0x03: 震动报警    0x0E 外电低电报警
	 * 0x04: 进围栏报警  0x11 关机报警
	 * 0x05: 出围栏报警  0x13 拆卸报警
	 * 0x06 超速报警
	 * 0x15 低电关机报警 0x17 伪基站报警
	 * 0xFF ACC 关   0xFE ACC 开
	 */
	
	public static Map<Integer, Integer> alarmTypeMap= new HashMap<Integer, Integer>();
	static {
		alarmTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmTypeMap.put(0x06, AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
		alarmTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmTypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
		alarmTypeMap.put(0x17, AlarmTypeConstant.ALARM_TYPE_WEI_CELL);
		alarmTypeMap.put(0x13, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
		alarmTypeMap.put(0xFF, AlarmTypeConstant.ALARM_TYPE_ACC_CLOSE);
		alarmTypeMap.put(0xFE, AlarmTypeConstant.ALARM_TYPE_ACC_OPEN);
		alarmTypeMap.put(0x0E, AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
	}
	
	public static Map<Integer, Integer> bitAlarmMap = new HashMap<Integer, Integer>();
	static {
		bitAlarmMap.put(0B011, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
	}
	
	

}
