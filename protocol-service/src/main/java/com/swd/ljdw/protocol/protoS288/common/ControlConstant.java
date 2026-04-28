/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 *  @author gsb
 *
 * @date 2020年4月20日  
 */
public class ControlConstant {
	public static final String DM ="DM";
	public static final String DSJG ="DSJG";
	public static final String QXBJ ="QXBJ";
	public static final String HFYL ="HFYL";
	public static final String GBYL ="GBYL";
	public static final String JIANTING ="JIANTING";
	public static final String SPEEDALARM ="SPEEDALARM";
	public static final String STOPALARM ="STOPALARM";
	public static final String ACCTO ="ACCTO";
	public static final String CXSMSCONFIG ="CXSMSCONFIG";
	public static final String SZSMSCONFIG ="SZSMSCONFIG";
	public static final String CXCS ="CXCS";
	public static final String YLSZ ="YLSZ";
	public static final String CXPHONE ="CXPHONE";
	public static final String SZPHONE ="SZPHONE";
	public static final String OUTPOWER ="OUTPOWER";
	public static final String FUN ="FUN";
	public static final String VERSION = "VERSION#";
	public static final String CONFIGFUN ="CONFIGFUN";
	public static final String TIMEZONE ="TIMEZONE";
	public static final String CONFIGOILCHANGE ="CONFIGOILCHANGE";
	public static final String DISMISSALARM ="DISMISSALARM";//取消报警
	public static final String DX ="DX";//短信调度
	/** 远程抓拍 */
	public static final String CAPTURE = "CAPTURE";
	/** 补传，网关自用 */
	public static final String SUPPLEMENT = "SUPPLEMENT";
	/** 定时拍照 */
	public static final String AUTO_CAPTURE = "AUTOCAPTURE";
	/** 取消定时拍照 */
	public static final String CANCEL_PHOTO = "CANCELPHOTO#";
	/**
	 * 报警类型指令前缀。整合断电报警、平台报警类型设置、短信报警类型设置
	 * 完整指令 ALARM,OUTPOWER,a,CONFIGFUN,a,b,c,d,e,f,SZSMSCONFIG,a,b,c,d
 	 */
	public static final String ALARM_PREFIX = "ALARM,";
	/** 设置RFID */
	public static final String SET_RFCODE = "RFCODE,";
	/** 查询RFID */
	public static final String RFCODE = "RFCODE#";
	/** 清除RFID */
	public static final String RFCLR = "RFCLR#";

	/**
	 * 批量写入管理员号码
	 */
	public static final String SET_RFCODE_MANAGE = "ADMINRF,";

	/**
	 * 清楚管理员RFID设置
	 */
	public static final String DEL_MANAGE = "ADMINRCLR#";


	/**
	 * 清楚管理员RFID设置
	 */
	public static final String DEL_ABNORAMAL = "RFCLR#";

	/**
	 * 批量写入普通Id号码
	 */
	public static final String SET_RFCODE_ABNORMAL = "RFCODE,";

	/** 命令分隔符 */
	public static final String CONTROL_DELIMITER = ",";
	
	public static final Map<String, Integer> CONTROL_PARAM_MAP;
	static {
		Map<String, Integer> tempMap = new HashMap<>();
		tempMap.put(DM, 0x30);
		tempMap.put(DSJG, 0x34);
		tempMap.put(QXBJ, 0x37);
		tempMap.put(HFYL, 0x38);
		tempMap.put(GBYL, 0x39);
		tempMap.put(JIANTING, 0x3E);
		tempMap.put(SPEEDALARM, 0x3f);
		tempMap.put(STOPALARM, 0x40);
		tempMap.put(ACCTO, 0x5f);
		tempMap.put(CXSMSCONFIG, 0x7A);
		tempMap.put(SZSMSCONFIG, 0x7A);
		tempMap.put(CXCS, 0x7c);
		tempMap.put(YLSZ, 0x64);
		tempMap.put(CXPHONE, 0x68);
		tempMap.put(SZPHONE, 0x68);
		tempMap.put(OUTPOWER, 0x41);
		tempMap.put(FUN, 0x3d);
		tempMap.put(CONFIGFUN, 0x6A);
		tempMap.put(TIMEZONE, 0x6c);
		tempMap.put(CONFIGOILCHANGE, 0x64);
		tempMap.put(DISMISSALARM, 0x37);
		tempMap.put(CAPTURE, 0x55);
		tempMap.put(SUPPLEMENT, 0x55);
		tempMap.put(AUTO_CAPTURE, 0x77);
		tempMap.put(CANCEL_PHOTO, 0x74);
		tempMap.put(DX, 0x3A);
		tempMap.put(SET_RFCODE, 0x3A);
		tempMap.put(RFCODE, 0x3A);
		tempMap.put(RFCLR, 0x3A);
		tempMap.put(SET_RFCODE_MANAGE, 0xA1);
		tempMap.put(DEL_MANAGE, 0xA1);
		CONTROL_PARAM_MAP = Collections.unmodifiableMap(tempMap);
	}

	public static Integer getCmd(String cmdIdentity) {
		return CONTROL_PARAM_MAP.get(cmdIdentity);
	}
}
