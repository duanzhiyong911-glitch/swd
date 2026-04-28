package com.swd.ljdw.user.constant;

import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 平台信息
 * @author Leon
 * 2018年4月26日 下午4:03:20
 */
@Slf4j
@Component
public class PlatformConstant {
	public static String machineNameIndex="gpsnow";
	private static String dayKeyAddrParsePlatform="";
	private static String monthKeyAddrParsePlatform="";
	private static String addrParsePlatformPriority="";
	
	public static int EXPIRE_DELAY_DAYS=7;
	
	public static boolean dbCarStatus = false;
	
	public static boolean timeLogFlag = false;
	
	public static String  interiorURL = "http://www.gpsnow.net/page/baiduPosition.html?";
	
	public static String foreignURL = "https://www.google.com/maps?q=";

	public static String tencentTakeAddressURL = "https://apis.map.qq.com/ws/geocoder/v1/";

	public static String osmTakeAddressURL = "https://nominatim.openstreetmap.org/reverse";

	public static String latStr = "lat=";
	
	public static String lngStr = "lng=";
	
	public static int min  = 30;
	
	public static String oldGateH = "single";

	@Value("${web.platform.machineNameIndex}")
	public void setMachineNameIndex(String machineNameIndex) {
		PlatformConstant.machineNameIndex = machineNameIndex;
	}

	@Value("${web.platform.dayKeyAddrParsePlatform}")
	public void setDayKeyAddrParsePlatform(String dayKeyAddrParsePlatform) {
		PlatformConstant.dayKeyAddrParsePlatform = dayKeyAddrParsePlatform;
	}

	@Value("${web.platform.monthKeyAddrParsePlatform}")
	public void setMonthKeyAddrParsePlatform(String monthKeyAddrParsePlatform) {
		PlatformConstant.monthKeyAddrParsePlatform = monthKeyAddrParsePlatform;
	}

	@Value("${web.platform.addrParsePlatformPriority}")
	public void setAddrParsePlatformPriority(String addrParsePlatformPriority) {
		PlatformConstant.addrParsePlatformPriority = addrParsePlatformPriority;
	}

	@Value("${web.platform.dbCarStatus}")
	public void setDbCarStatus(boolean dbCarStatus) {
		PlatformConstant.dbCarStatus = dbCarStatus;
	}

	@Value("${web.platform.timeLogFlag}")
	public void setTimeLogFlag(boolean timeLogFlag) {
		PlatformConstant.timeLogFlag = timeLogFlag;
	}

	@Value("${web.platform.min}")
	public void setMin(int min) {
		PlatformConstant.min = min;
	}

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
	
	public static Map<String,Integer> getMonthKeyMapInfo() {
		Map<String,Integer> map = new HashMap<>();
		String[][] monthKeyInfos = splitByDoubleColumns(monthKeyAddrParsePlatform);
		for(String[] monthKeyInfo:monthKeyInfos) {
			map.put(monthKeyInfo[0], Integer.valueOf(monthKeyInfo[1]));
		}
		return map;
	}
	
	public static String[] getKeyPriorityInfo() {
		return splitByOneColumn(addrParsePlatformPriority);
	}
	
	private static String[] splitByOneColumn(String data){
		if(StringUtil.isEmpty(data)) {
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
	
	public static void main(String[] args) {
		System.out.println(getMonthKeyMapInfo());
	}
	
}
