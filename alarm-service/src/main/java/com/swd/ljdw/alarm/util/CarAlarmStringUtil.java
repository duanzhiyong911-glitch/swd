package com.swd.ljdw.alarm.util;

import org.apache.commons.lang3.StringUtils;

/**
 * 告警字符串工具
 * @author Leon
 * 2017年10月22日 下午5:08:28
 */
public class CarAlarmStringUtil {
	public static String msdModel="您的爱车%s发生%s，请及时处理";

	public static String defaultMsgModel="Your car %s occurs%s, please deal with it in time";
	
	/**
	 * 获取告警字符串
	 * @param machineName
	 * @param alarmTime
	 * @param address
	 * @param alarm
	 * @return
	 */
	public static String getAlarm(String machineName,String alarm){
        return String.format(msdModel, machineName,alarm);
    }

	public static String getAlarm(String msdModel, String machineName,String alarm){
		return String.format(StringUtils.isBlank(msdModel) ? defaultMsgModel : msdModel, machineName, alarm);
	}


	public static void main(String[] args){
		System.out.println(getAlarm("1","3"));
	}

}
