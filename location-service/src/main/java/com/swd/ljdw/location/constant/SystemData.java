package com.swd.ljdw.location.constant;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 系统数据
 * @author Leon
 * 2017年3月8日 下午5:11:40
 * 2025-11-20 废弃，请用CarConstant代替
 * */
@Deprecated
public class SystemData {
	/**车辆id、IMEI哈希*/
	public static Map<Long,String> carIdImeiMap=new  ConcurrentHashMap<Long,String>((int)(10000/0.75+1));
	
	/**三年待机设备型号*/
	public static Map<Integer,String> treeYearMachineTypeMap=new HashMap<>();
	
	static{
		treeYearMachineTypeMap.put(2, "S05");
		treeYearMachineTypeMap.put(6, "S08");
		treeYearMachineTypeMap.put(30, "S18");
		treeYearMachineTypeMap.put(31, "S03");
		treeYearMachineTypeMap.put(32, "S08S");
		treeYearMachineTypeMap.put(78, "S19");
		treeYearMachineTypeMap.put(83, "S03A");
		treeYearMachineTypeMap.put(93, "S05L");
	}
	
}
