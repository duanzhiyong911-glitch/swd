package com.swd.ljdw.alarm.constant;

import java.util.HashMap;
import java.util.Map;

/**
 * APP告警开关配置
 * @author Leon
 * 2019年3月19日 上午10:34:35
 */
@Deprecated
//modify on 2019-08-30 不再通过appPush/getPushInfo.do接口维护开关设置数
//通过接口userCarAlarmSwitch/getAllByUserId.do，由客户端计算获得
//这样可以避免开关变动时，APP数量显示异常
public class AppAlarmSwitch {
	/**一般用户开关哈希*/
	public static Map<Integer,Integer> alarmSwitchMap=new HashMap<Integer,Integer>();
	
	/**一般用户开关哈希*/
	public static Map<Integer,Integer> FKAlarmSwitchMap=new HashMap<Integer,Integer>();
	
	static{
		alarmSwitchMap.put(1, 1);
		alarmSwitchMap.put(2, 2);
		alarmSwitchMap.put(3, 3);
		alarmSwitchMap.put(4, 4);
		alarmSwitchMap.put(5, 6);
		alarmSwitchMap.put(7, 7);
		alarmSwitchMap.put(8, 8);
		alarmSwitchMap.put(10, 10);
		alarmSwitchMap.put(11, 11);
		alarmSwitchMap.put(12, 12);
		alarmSwitchMap.put(13, 13);
		alarmSwitchMap.put(14, 14);
		alarmSwitchMap.put(15, 15);
		alarmSwitchMap.put(16, 16);
		alarmSwitchMap.put(20, 20);
		alarmSwitchMap.put(21, 21);
		alarmSwitchMap.put(28, 28);
		alarmSwitchMap.put(29, 29);
		alarmSwitchMap.put(30, 30);
		alarmSwitchMap.put(31, 31);
		alarmSwitchMap.put(32, 32);
		alarmSwitchMap.put(33, 33);
		alarmSwitchMap.put(40, 40);
		alarmSwitchMap.put(45, 45);
		alarmSwitchMap.put(50, 50);
		alarmSwitchMap.put(55, 55);
		alarmSwitchMap.put(60, 60);
		
		FKAlarmSwitchMap.putAll(alarmSwitchMap);
		FKAlarmSwitchMap.put(24, 24);
		FKAlarmSwitchMap.put(25, 25);
	}
	
	public static void main(String[] args){
		System.out.println(alarmSwitchMap.size());
		System.out.println(FKAlarmSwitchMap.size());
	}

}
