package com.swd.ljdw.protocol.protoJT794To8687.common;

import com.swd.ljdw.protocol.constant.ImeiHead;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2019年12月26日 下午3:41:17
*/  
public class PacketConstant {
	
	public static final int PKG_MIN_LEN = 12 + 0 + 1;
	
	// 标识位
	public static final int PKG_DELIMITER = 0x7e;

	// 终端通用应答
	public static final int MSG_ID_TERMINAL_COMMON_RESP = 0x0001;
	// 终端心跳
	public static final int MSG_ID_TERMINAL_HEART_BEAT = 0x0002;
	// 终端注册
	public static final int MSG_ID_TERMINAL_REGISTER = 0x0100;
	// 终端注销
	public static final int MSG_ID_TERMINAL_LOG_OUT = 0x0003;
	// 终端鉴权
	public static final int MSG_ID_TERMINAL_AUTHENTICATION = 0x0102;
	// 位置信息汇报
	public static final int MSG_ID_TERMINAL_LOCATION_INFO_UPLOAD = 0x0200;
	
	public static final int POS_BAT_UP = 0x0704;//定位数据批量上传
	
	public static final int G480_ATTACH_ID_LBS_LOCATION_EXT = 0x53;
	//S24L wifi定位
	public static final int ATTACH_ID_WIFI_LOCATION_54 = 0x54;
	
	// 胎压数据透传
	public static final int MSG_ID_TERMINAL_TRANSMISSION_TYRE_PRESSURE = 0x0600;
	public static final int TER_MULTIMEDIA_EVENT_INFORMATION_UPLOAD = 0x0800;// 多媒体事件信息上传
	public static final int TER_VOICE_UP = 0x0801;// 多媒体数据上报
	
	// 查询终端参数应答
	public static final int MSG_ID_TERMINAL_PARAM_QUERY_RESP = 0x0104;

	
	// 终端通用应答
	public static final int MSG_ID_TERMINAL_STRING_RESP = 0x0001;

	public static final int MSG_ID_TERMINAL_STRING_RESP_90 = 0x0900;
	public static final int MSG_ID_TERMINAL_STRING_RESP_6006 = 0x6006;

	// 平台通用应答
	public static final int CMD_COMMON_RESP = 0x8001;
	// xyr文本信息应答
	public static final int CMD_COMMON_RESP_XYR = 0x0701;

	// 终端注册应答
	public static final int CMD_TERMINAL_REGISTER_RESP = 0x8100;
	
	//文本信息下发
	public static final int CMD_COMMAND = 0x8300;
	public static final int CMD_COMMAND_EX = 0x8900;
//    public const int SET_TER_PARAM = 0x8103;//设置终端参数
//    public const int STRING_ORDER = 0x8300;//文本信息下发
	// 设置终端参数
	public static final int CMD_TERMINAL_PARAM_SETTINGS = 0X8103;
	// 查询终端参数
	public static final int CMD_TERMINAL_PARAM_QUERY = 0x8104;
	
	public static final int TER_CONTROL = 0x8105;//控制终端
	
	//附加信息
	public static final int ATTACH_ID_MILEAGE = 0x01;
	
	//附加信息中的扩展信息
	//附加扩展标识
	public static final int ATTACH_FLAG = 0xeb;
	
	public static final int ATTACH_EXT_FLAG_89 = 0x0089;
	
	public static final int ATTACH_EXT_FLAG_C5 = 0x00C5;

	public static final int ATTACH_EXT_FLAG_B9 = 0x00B9;

	//电压
	public static final int ATTACH_EXT_ID_VOLTAGE = 0x002d;
	public static final int ATTACH_ID_VOLTAGE_S19 = 0xD3;
	//电量百分比
	public static final int ATTACH_EXT_ID_POWER_PERCENT = 0x00a8;
	public static final int ATTACH_ID_POWER_PERCENT_S19 = 0xD4;
	public static final int ATTACH_ID_POWER_PERCENT_G480 = 0x04;

	//温度
	public static final int ATTACH_ID_TEMPERATURE_S5LC = 0x05;
	//油量
	public static final int ATTACH_ID_OIL_S5LC = 0xE0;
	//ICCID
	public static final int ATTACH_EXT_ID_ICCID = 0x00B2;
	/** 电压 */
	public static final int ATTACH_ID_VOLTAGE = 0x82;
	/** 多基站定位 */
	public static final int ATTACH_ID_MULTI_LBS_LOCATION = 0x9F;
	/** S28L多基站定位 */
	public static final int ATTACH_ID_S28L_LBS_LOCATION = 0xE1;
	/** ICCID */
	public static final int ATTACH_ID_ICCID_S718L = 0xCC;
	/** 高度（米） */
	public static final int ATTACH_ID_HIGH= 0xCD;
	/** 电量百分比 */
	public static final int ATTACH_ID_POWER_PERCENT_S718L = 0xE1;
	//电池电量百分比
	public static final int ATTACH_ID_BATTERY_PERCENT = 0xE4;
	
	
	//电压
	public static final int ATTACH_ID_EXTERNAL_VOLTAGE = 0xE2;
	//报警信息S28L
	public static final int ATTACH_ID_ALARM = 0xE7;

	//定位方式
	public static final int ATTACH_EXT_ID_LOCATE_TYPE = 0x00c5;
	//报警信息，目前只用于S13设备协议,获取震动报警,光感报警，低压报警0x00c5
	public static final int ATTACH_EXT_ID_ALARM = 0x00c5;
	//设置参数id
	public static final int ATTACH_ID_SETTING = 0x8103;
	//闹钟
	//0xFFFF0002
	public static final byte[] ATTACH_ID_CLOCK_WAKE = {(byte) 0xFF,(byte)0xFF,0x00,0x02};
	//定时回传
	//0x00000029
	public static final byte[] ATTACH_ID_CALLBACK = {0x00,0x00,0x00,0x29};
	//拆机报警
	public static final byte[] ATTACH_ID_UNPACK = {(byte) 0xFF,(byte)0xFF,0x00,0x19};

	//S105L、R12L、R16L、S718L、S708L、V8S、R12LS LBS定位
	public static final int ATTACH_ID_LBS_LOCATION = 0x5D;

	// R16L 电压
	public static final int ATTACH_ID_VOLTAGE_EXT = 0x2B;
	// R16L 状态扩展
	public static final int ATTACH_ID_STATUS = 0x57;
	public static final int ATTACH_ID_WIFI_LOCATION_EC = 0xEC;

	//查询设置参数
	public static final int REFENCE_PARAM = 0x8104;
	//设置闹钟模式和定时定位模式时需要同时发送以下数据
	//7E-82-02-00-06-08-02-92-00-00-05-00-03-00-00-00-00-0E-10-06-7E
	public static final byte[] COMMON_DATA = {0x7E,(byte)0x82,0x02,0x00,0x06,0x08,0x02,(byte)0x92,0x00,0x00,0x05,0x00,0x03,0x00,0x00,0x00,0x00,0x0E,0x10,0x06,0x7E};
	
	public static final int APN = 0x00000083;
	public static final int ALARM = 0xFFFF0002;
	public static final int LOCATE_MODE = 0xFFFF0004;
	public static final int DISMANTLING = 0xFFFF0019;
	public static final int AGPS = 0xFFFF001A;

	// =====================================XYR=========================================================
	/** 油量 0.1L */
	public static final int ATTACH_ID_OIL_XYR = 0x02;
	/** 无线网络信号强度 */
	public static final int ATTACH_ID_SIGNAL_XYR = 0x30;
	/** 电量百分比 */
	public static final int ATTACH_ID_POWER_PERCENT_XYR = 0x10;
	/** 温度 */
	public static final int ATTACH_ID_TEMPERATURE_XYR = 0x51;
	/** 湿度 */
	public static final int ATTACH_ID_HUMIDITY_XYR = 0x52;
	/** 2G多基站定位 */
	public static final int ATTACH_ID_MULTI_2G_XRY_LOCATION = 0x53;
	/** wifi */
	public static final int ATTACH_ID_MULTI_WIFI_XRY = 0x54;
	/** 4G多基站定位 */
	public static final int ATTACH_ID_MULTI_4G_XRY_LOCATION = 0x55;
	/** Xyr电压解析 */
	public static final int ATTACH_ID_XYR_VOLTAGE_EXT = 0xFE;

	public static String phoneToImei(String phone) {
		return ImeiHead.JT794_86877 + phone.substring(2);
	}

	public static String imeiToPhone(String imei) {
		//补1 组成合法的手机号码
		return "01" + imei.replaceFirst(ImeiHead.JT794_86877, "");
	}
}
