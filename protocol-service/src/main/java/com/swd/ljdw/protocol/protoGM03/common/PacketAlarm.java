package com.swd.ljdw.protocol.protoGM03.common;

import java.util.HashMap;
import java.util.Map;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月13日 下午2:28:54
*/  
public class PacketAlarm {
//	0x01	断电报警
//	0x02	SOS报警
//	0x03	电池低电报警
//	0x04	震动报警
//	0x05	位移报警
//	0x06	进入盲区报警
//	0x07	离开盲区报警
//	0x08	GPS天线开路报警
//	0x09	GPS天线短路报警
//	0x0a	光感报警
//	0x0b	磁感报警
//	0x0c	防拆报警
//	0x0d	超速报警
//	0x0e	信号屏蔽报警
//	0x0f	伪基站报警
	public static Map<Integer,Integer> alarmTypeMap=new HashMap<>();
	static{
		alarmTypeMap.put(1, AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		alarmTypeMap.put(2, AlarmTypeConstant.ALARM_TYPE_SOS);
		alarmTypeMap.put(3, AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
		alarmTypeMap.put(4, AlarmTypeConstant.ALARM_TYPE_SHAKING);
		alarmTypeMap.put(5, AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
		alarmTypeMap.put(0x0a, AlarmTypeConstant.ALARM_TYPE_LIGHT);
		alarmTypeMap.put(0x0b, AlarmTypeConstant.ALARM_TYPE_ELE);
		alarmTypeMap.put(0x0c, AlarmTypeConstant.ALARM_TYPE_TEAR);
		alarmTypeMap.put(0x0e, AlarmTypeConstant.ALARM_TYPE_SIGNAL);
		alarmTypeMap.put(0x0f, AlarmTypeConstant.ALARM_TYPE_WEI_CELL);
	}
	
}
