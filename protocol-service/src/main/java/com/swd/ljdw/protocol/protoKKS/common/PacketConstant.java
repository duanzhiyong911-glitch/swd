/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.common;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
public class PacketConstant {
	
	//起始位
	public static final byte[] START_CORE = new byte[] {0x68,0x68};
	// ip请求数据包起始位
	public static final byte[] START_CORE_IP = new byte[] {0x78,0x78};

	public static final byte[] HEART_RSP_START_CODE = {0x54,0x68};
	//停止位
	public static final byte[] END_CORE = new byte[] {0x0D,0x0A};
	/**GPS定位包*/
	public static final int CMD_GPS = 0x10;
	/**心跳包*/
	public static final int CMD_HEART = 0x1A;
	//基础包长度
	public static final int LEN_BASEPKG =5;
	/**终端指令回复*/
	public static final int CMD_ADDRESS = 0x1B;
	/**终端指令回复（旧）*/
	public static final int CMD_ORDER_ADDRESS = 0x17;
	/**在线指令下发*/
	public static final int CMD_ORDER = 0x1C;
	/** ip请求数据包 */
	public static final int CMD_IP = 0x00;
	
	
	public static String parseImei(String string) {
		
		StringBuffer bf = new StringBuffer(string);
		bf.deleteCharAt(0);
		return bf.toString();
	}

	

}
