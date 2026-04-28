/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.common;

/**
 *  @author gsb
 *
 * @date 2020年1月14日  
 */
public class PackageConstant {
	
	/**起始位*/
	public static final byte[] START_CODE=  {0x78, 0x78};
	public static final byte[] START_CODE_EX = { 0x79, 0x79 };
	public static final byte[][] START_LIST = {START_CODE,START_CODE_EX};
	/**结束位*/
	public static final byte[] END_CODE = { 0x0D, 0x0A };

	/**登录信息*/
	public static final int  CMD_LOGIN =  0x01;
	
	/**定位数据---*/
	/**定位数据*/
	public static final int CMD_POS_EX = 0x12;
	//定位信息
	public static final int CMD_POS = 0x22;
	/**状态扩展包*/
	public static final int  CMD_STATUS_EX_B3 = 0xB3;
	public static final int CMD_POS10 = 0x10;
	public static final int CMD_POS_LBS = 0x18;
	public static final int CMD_POS_LBS_2C = 0x2C;

	public static final int CMD_POS_LBS_4G = 0x19;
	public static final int CMD_POS_WIFI = 0xF3;

	public static final int CMD_POSA0 = 0xA0;
	public static final int CMD_POS_LBS_A1 = 0xA1;
	public static final int CMD_POS_WIFI_A2 = 0xA2;

	/**状态信息*/
	public static final int CMD_STATUS = 0x13;
	/**状态信息2*/
	public static final int CMD_STATUS_EX = 0x23;

	/**状态信息0x36*/
	public static final int CMD_STATUS_EX_36 = 0x36;
	/**字符串信息*/
	public static final int CMD_STRING = 0x15;
	/**报警信息*/
	public static final int CMD_ALARM_EX = 0x16;
	/**报警信息数据*/
	public static final int CMD_ALARM = 0x26;
	/**报警信息数据*/
	public static final int CMD_ALARM_A3 = 0xA3;

	/**报警信息数据*/
	public static final int CMD_ALARM_A5 = 0xA5;

	/**获取地址*/
	public static final int  CMD_GET_ADDR = 0x1A;
	/**时间同步*/
	public static final int  CMD_GET_TIME = 0x1F;
	/**上下班打卡信息数据*/
	public static final int  CMD_PUNCH_IN_OUT = 0xB0;


	/**服务器向终端发送指令信息---*/
	/**下发指令*/
	public static final int CMD_ORDER = 0x80;
	/**字符串信息*/
	public static final int CMD_STRING_EX = 0x21;
	/**终端回复81*/
	public static final int CMD_STRING_81 =0x81;
	/**录音信息*/
	public static final int CMD_VOICE_UPLOAD_EX = 0x8D;
	/**录音信息*/
	public static final int CMD_BIG_VOICE_UPLOAD_EX = 0x8F;
	/**
	 * 终端信息上报
	 * 0x0A：ICCID信息
	 * 0x0B：录音包标识
	 * 0xAA：CANBUS数据
	 */
	public static final int CMD_TER_INFO_EX_UP = 0x94;

	/**
	 * CANBUS数据
	 */
	public static final int CMD_TER_INFO_SUB_EX_CAN = 0xAA;

	/**RFID数据*/
	public static final int CMD_RFID_PKG = 0x30;

	/**
	 * 蓝牙传感器数据
	 */
	public static final int CMD_TER_BLUETOOTH_ID = 0XBE;

	/**录音包大小上报*/
	public static final int  CMD_VOICE_PKGCNT_UP = 0x31;
	/**分包数据上传*/
	public static final int CMD_VOICE_PKG_DATA_UP = 0x32;
	/**录音文件确认报文*/
	public static final int CMD_VOICE_CONFIRM = 0x33;

	/**LBS信息*/
	public static final int LBS_INFO = 0x34;

	/**时间同步*/
	public static final int  CMD_GET_TIME_RSP_LEN = 11;
	/**基础包长度*/
	public static final int LEN_BASEPKG = 10;
	
	public static final int INDEX_CMD =3;
	//语言
	public static final int CMD_LANG_81 = 0x81;
	public static final int CMD_LANG_82 = 0x82;

	// 电池电压扩展项id
	public static final int BATTERY_VOLTAGE_ATTACH_ID = 0x0018;
	
}
