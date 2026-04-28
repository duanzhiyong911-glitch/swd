package com.swd.ljdw.protocol.protoBSJS15.common;

import java.util.HashMap;
import java.util.Map;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月13日 下午2:28:54
*/  
public class PacketAlarm {
//	0x00 正常
//	0x01 SOS 求救
//	0x02 断电报警
//	0x03 震动报警
//	0x04 进围栏报警
//	0x05 出围栏报警
//	0x06 超速报警
//	0x09 位移报警
//	0x0A 伪基站报警
//	0x0C 非法拆除报警
	public static Map<Integer,Integer> alarmTypeMap=new HashMap<>();
	static{
		alarmTypeMap.put(0x01, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmTypeMap.put(0x02, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmTypeMap.put(0x03, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmTypeMap.put(0x09, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmTypeMap.put(0x0A, AlarmTypeConstant.ALARM_TYPE_WEI_CELL);
		alarmTypeMap.put(0x0C, AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
	}
//	110：超速报警
//	101：超时报警（疲劳驾驶）
//	100： SOS 求救
//	011：低电报警
//	010：断电报警
//	001：震动报警
//	000：正常
	public static Map<Integer,Integer> bitAlarmMap=new HashMap<>();
	static{
		bitAlarmMap.put(0B101, AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT);
		bitAlarmMap.put(0B011, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
	}
}
