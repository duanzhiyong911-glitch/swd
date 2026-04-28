package com.swd.ljdw.commons.constant;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * 平台信息
 *
 * @author Leon  2018年4月26日 下午4:03:20
 * @version 1.0
 * @since 2023 -08-02 17:16:24
 */
@Slf4j
@Component
public class PlatformConstant {
	public static String machineNameIndex="gpsnow";
	private static String dayKeyAddrParsePlatform="";
	private static String monthKeyAddrParsePlatform="";
	private static String addrParsePlatformPriority="";

	/**
	 * The constant EXPIRE_DELAY_DAYS.
	 */
	public static int EXPIRE_DELAY_DAYS=7;

	/**
	 * The constant dbCarStatus.
	 */
	public static boolean dbCarStatus = false;

	/**
	 * The constant timeLogFlag.
	 */
	public static boolean timeLogFlag = false;

	/**
	 * The Interior domain.
	 */
	public static String interiorDomain = "http://www.gpsnow.net";
	/**
	 * The Interior url.
	 */
	public static String  interiorURL = "http://www.gpsnow.net/page/baiduPosition.html?";

	/**
	 * The constant foreignURL.
	 */
	public static String foreignURL = "https://www.google.com/maps?q=";

	/**
	 * The constant tencentTakeAddressURL.
	 */
	public static String tencentTakeAddressURL = "https://apis.map.qq.com/ws/geocoder/v1/";

	/**
	 * The constant osmTakeAddressURL.
	 */
	public static String osmTakeAddressURL = "https://nominatim.openstreetmap.org/reverse";

	public static String googleTakeAddressURL = "https://maps.googleapis.com/maps/api/geocode/json";
	public static String pickPointTakeAddressURL = "https://api.pickpoint.io/v1/reverse/";
	public static String gaodeTakeAddressURL = "https://restapi.amap.com/v3/geocode/regeo";

	/**
	 * The constant latStr.
	 */
	public static String latStr = "lat=";

	/**
	 * The constant lngStr.
	 */
	public static String lngStr = "lng=";

	/**
	 * The constant min.
	 */
	public static int min  = 30;

	/**
	 * The constant oldGateH.
	 */
	public static String oldGateH = "single";

	/**
	 * Sets machine name index.
	 *
	 * @param machineNameIndex the machine name index
	 */
	@Value("${web.platform.machineNameIndex}")
	public void setMachineNameIndex(String machineNameIndex) {
		PlatformConstant.machineNameIndex = machineNameIndex;
	}

	/**
	 * Sets day key addr parse platform.
	 *
	 * @param dayKeyAddrParsePlatform the day key addr parse platform
	 */
	@Value("${web.platform.dayKeyAddrParsePlatform}")
	public void setDayKeyAddrParsePlatform(String dayKeyAddrParsePlatform) {
		PlatformConstant.dayKeyAddrParsePlatform = dayKeyAddrParsePlatform;
	}

	/**
	 * Sets month key addr parse platform.
	 *
	 * @param monthKeyAddrParsePlatform the month key addr parse platform
	 */
	@Value("${web.platform.monthKeyAddrParsePlatform}")
	public void setMonthKeyAddrParsePlatform(String monthKeyAddrParsePlatform) {
		PlatformConstant.monthKeyAddrParsePlatform = monthKeyAddrParsePlatform;
	}

	/**
	 * Sets addr parse platform priority.
	 *
	 * @param addrParsePlatformPriority the addr parse platform priority
	 */
	@Value("${web.platform.addrParsePlatformPriority}")
	public void setAddrParsePlatformPriority(String addrParsePlatformPriority) {
		PlatformConstant.addrParsePlatformPriority = addrParsePlatformPriority;
	}

	/**
	 * Sets db car status.
	 *
	 * @param dbCarStatus the db car status
	 */
	@Value("${web.platform.dbCarStatus}")
	public void setDbCarStatus(boolean dbCarStatus) {
		PlatformConstant.dbCarStatus = dbCarStatus;
	}

	/**
	 * Sets time log flag.
	 *
	 * @param timeLogFlag the time log flag
	 */
	@Value("${web.platform.timeLogFlag}")
	public void setTimeLogFlag(boolean timeLogFlag) {
		PlatformConstant.timeLogFlag = timeLogFlag;
	}

	/**
	 * Sets min.
	 *
	 * @param min the min
	 */
	@Value("${web.platform.min}")
	public void setMin(int min) {
		PlatformConstant.min = min;
	}

	/**
	 * Gets day key map info.
	 *
	 * @return the day key map info
	 */
	public static Map<String,Integer> getDayKeyMapInfo() {
		Map<String,Integer> map = new HashMap<>();
		String[][] dayKeyInfos = splitByDoubleColumns(dayKeyAddrParsePlatform);
		for(String[] dayKeyInfo:dayKeyInfos) {
			map.put(dayKeyInfo[0], Integer.valueOf(dayKeyInfo[1]));
		}
		return map;
	}
	
//	public static String[][] getMonthKeyInfo() {
//		return splitByDoubleColumns(monthKeyAddrParsePlatform);
//	}

	/**
	 * Gets month key map info.
	 *
	 * @return the month key map info
	 */
	public static Map<String,Integer> getMonthKeyMapInfo() {
		Map<String,Integer> map = new HashMap<>();
		String[][] monthKeyInfos = splitByDoubleColumns(monthKeyAddrParsePlatform);
		for(String[] monthKeyInfo:monthKeyInfos) {
			map.put(monthKeyInfo[0], Integer.valueOf(monthKeyInfo[1]));
		}
		return map;
	}

	/**
	 * Get key priority info string [ ].
	 *
	 * @return the string [ ]
	 */
	public static String[] getKeyPriorityInfo() {
		return splitByOneColumn(addrParsePlatformPriority);
	}
	
	private static String[] splitByOneColumn(String data){
		if(CharSequenceUtil.isEmpty(data)) {
			return null;
		}
		return data.split(";");
	}
	
	private static String[][] splitByDoubleColumns(String data){
		if("".equals(data)||null==data) {
			return null;
		}
		String[] platforms = data.split(";");
		String[][] platformAmounts = new String[platforms.length][2];
		for(int i=0;i<platforms.length;i++) {
			String[] platform = platforms[i].split(":");
			platformAmounts[i][0] = platform[0];
			platformAmounts[i][1] = platform[1];
		}
		return platformAmounts;
	}

	/**
	 * The entry point of application.
	 *
	 * @param args the input arguments
	 */
	public static void main(String[] args) {
		System.out.println(getMonthKeyMapInfo());
	}
	
}
