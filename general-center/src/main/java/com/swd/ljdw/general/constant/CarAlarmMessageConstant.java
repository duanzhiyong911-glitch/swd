package com.swd.ljdw.general.constant;

import com.swd.ljdw.general.entity.pojo.AlarmCount;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByCar;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByDay;

import java.util.HashMap;
import java.util.Map;

/**
 * 告警数据国际化
 * @author Leon
 * 2018年8月8日 下午5:14:32
 */
public class CarAlarmMessageConstant {
	/**
	 * 分解告警总数（按天）
	 * @param alarmGroupByDay
	 * @return
	 */
	public static Map<Integer,String> getAlarmMap(AlarmGroupByDay alarmGroupByDay){
		Map<Integer,String> alarmMap=new HashMap<Integer,String>();
		
		if(alarmGroupByDay!=null&&alarmGroupByDay.getAlarmCounts()!=null){
			for(int i=0;i<alarmGroupByDay.getAlarmCounts().size();i++){
				AlarmCount alarmCount=alarmGroupByDay.getAlarmCounts().get(i);
				alarmMap.put(alarmCount.getAlarmType(), String.valueOf(alarmCount.getAlarmCount()));
			}
		}
		
		return alarmMap;
	}
	
	/**
	 * 分解告警总数（按车）
	 * @param alarmGroupByCar
	 * @return
	 */
	public static Map<Integer,String> getAlarmMap(AlarmGroupByCar alarmGroupByCar){
		Map<Integer,String> alarmMap=new HashMap<Integer,String>();
		
		if(alarmGroupByCar!=null&&alarmGroupByCar.getAlarmCounts()!=null){
			for(int i=0;i<alarmGroupByCar.getAlarmCounts().size();i++){
				AlarmCount alarmCount=alarmGroupByCar.getAlarmCounts().get(i);
				alarmMap.put(alarmCount.getAlarmType(), String.valueOf(alarmCount.getAlarmCount()));
			}
		}
		
		return alarmMap;
	}

}
