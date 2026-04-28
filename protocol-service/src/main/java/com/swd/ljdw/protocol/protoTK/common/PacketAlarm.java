package com.swd.ljdw.protocol.protoTK.common;

import java.util.HashMap;
import java.util.Map;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月13日 下午2:28:54
*/  
public class PacketAlarm {
	
	public static Map<String,Integer> alarmTypeMap=new HashMap<>();
	static{
		alarmTypeMap.put("help me", AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmTypeMap.put("low battery", AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmTypeMap.put("move", AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmTypeMap.put("ac alarm", AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmTypeMap.put("sensor alarm", AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmTypeMap.put("Fuel alarm", AlarmTypeConstant.ALARM_TYPE_OIL_CHANGE);
	}
	
}
