package com.swd.ljdw.alarm.constant;

import java.util.HashMap;
import java.util.Map;

/**
 *  二押点类型
 * @author Leon
 * 2018年8月17日 上午10:00:43
 */
public class UserFenceConstant {
	/**二押点类型*/
	public static Map<String,String> userFenceTypeMapCN=new HashMap<String,String>();
	public static Map<String,String> userFenceTypeMapEN=new HashMap<String,String>();

	static{
		userFenceTypeMapCN.put("0", "二押点");
		userFenceTypeMapCN.put("1", "担保公司");
		userFenceTypeMapCN.put("2", "拆机点");
		userFenceTypeMapCN.put("3", "二手交易市场");
		
		userFenceTypeMapEN.put("0", "Mortgage Point");
		userFenceTypeMapEN.put("1", "Guarantee company");
		userFenceTypeMapEN.put("2", "Disassemble point");
		userFenceTypeMapEN.put("3", "Second-hand market");
	}
	
	/**
	 * 获取二押点类型
	 * @param userFenceType
	 * @param lang
	 * @return
	 */
	public static String getUserFenceType(String userFenceType,String lang){
		if(lang.contains("CN")){
			return userFenceTypeMapCN.get(userFenceType);
		}else{
			return userFenceTypeMapEN.get(userFenceType);
		}
	}
}
