/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.common;

import java.util.HashMap;
import java.util.Map;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

/**
 *  @author gsb
 *
 * @date 2020年4月14日  
 */
public class PacketAlarm {
	
	
	public static Map<Integer, Integer>alarmCodeMap = new HashMap<Integer, Integer>();
	static {
		alarmCodeMap.put(0x1, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmCodeMap.put(0x2, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmCodeMap.put(0x3, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmCodeMap.put(0x4, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmCodeMap.put(0x6, AlarmTypeConstant.ALARM_TYPE_DOOR_OPENED);
		alarmCodeMap.put(0x7, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmCodeMap.put(0x8, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
		alarmCodeMap.put(0x9, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
	}

}
