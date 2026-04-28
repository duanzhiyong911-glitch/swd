/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.common;


import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;

/**
 *  @author gsb
 *
 * @date 2020年4月14日  
 */
public class PackageConstant {

	
	   /**登录*/
		public static final int CMD_LOGIN = 0x01;
		/**登录服务器应答*/
		public static final int CMD_LOGIN_RSP = 0x81;
	   /**心跳*/
		public static final int CMD_STATUS = 0x02;
		/**心跳应答*/
		public static final int CMD_STATUS_RSP = 0x82;
		/**位置上报*/
		public static final int CMD_POSITION = 0x05;
		/**告警上报*/
		public static final int CMD_ALARM = 0x06;
		/**告警应答*/
		public static final int CMD_ALARM_RSP = 0x86;
		/**位置上报*/
		public static final int CMD_POSITION_EX = 0x10;
		/**位置上传应答*/
		public static final int CMD_POSITION_EX_RSP = 0x90;
		/**指令下发*/
		public static final int CMD_TERCONTROL = 0x09;
		/**请求AGPS*/
		public static final int CMD_AGPS = 0x11;
		/**精简批量位置报文*/
		public static final int CMD_CONCISE_POSITION = 0x13;
		/**查询参数*/
		public static final int CMD_QUERY_PARAM = 0x83;
		/**设置参数*/
		public static final int CMD_SET_PARAM = 0x84;
		/**后台远程控制结果*/
		public static final int CMD_CONTROL_RSP = 0x89;
		/**该协议没有流水号的概念，定死0*/
		public static final int SerNo =0;
		//基础包长度
		public static final int Base_Pkg_Len = 5;
		//最大长度
		public static final int Max_Len = 10240;
		//imei开头
		public static final String Imei_Head = "8600";
		
		public static final int IMEI_LEN = 15;
		
		public static final int CMD_VERSION = 0x01;
		
//		public static final String CMD_EXDATE = "700101000000";
		
//		public static final String CMD_DATE = "1970-01-01 00:00:00";
		
		public static final Double GPS_SPEED_LEN = 1.852;
		
		public static final Double BASE_LOCATION = 1000000.0;
		
		public static String SZ_ORDER_HEAD = "SZCS,";
		public static String CX_ORDER_HEAD = "CXCS,";
		public static String CONTROL_ORDER_HEAD = "CONTROL,";
		public static String CONTROL_KY = "CONTROL,KY";
		public static String CONTROL_DY = "CONTROL,DY";
		public static String CONTROL_SF = "CONTROL,SF";
		public static String CONTROL_CF = "CONTROL,CF";
		
//		public static long parseTime() {
//			return DateTimeUtil.bcdUTCStringToDateTime(CMD_EXDATE).getTime();
//		}
		
		public static String parseImei(byte[] data ,int index,int length) {
            byte[] tmp = BitOperator.getByteRange(data, index, length);
            Long imeiTail = Long.valueOf(HexStringUtils.toHexString(tmp).replaceAll("F", ""));
            String imei = Imei_Head+NumberUtils.addZeroForNum(imeiTail, 11);
			return imei;			
		}
		
//		private static String deleteCharString8(String sourceString, char chElemData) {
//		        StringBuffer stringBuffer = new StringBuffer("");
//		        for (int i = 0; i < sourceString.length(); i++) {
//		            if (sourceString.charAt(i) != chElemData) {
//		                stringBuffer.append(sourceString.charAt(i));
//		            }
//		        }
//		        return stringBuffer.toString();
//		}
//		
//		private static String append0ToString(String source,int index) {
//			
//			StringBuffer stringBuffer = new StringBuffer(source);
//			for (int i = 0; i < IMEI_LEN-index-Imei_Head.length(); i++) {
//			     stringBuffer.append("0");	
//			}
//			return stringBuffer.toString();
//		}
		
		public static void main(String[] args) {
//			System.out.println(parseTime());
			byte[] data = HexStringUtils.hexString2Bytes("00 34 25 11 5F FF FF FF FF".replaceAll(" ", ""));
			System.out.println("imei="+parseImei(data, 0, 9));
			byte[] data1 = HexStringUtils.hexString2Bytes("003425087FFFFFFFFF");
			System.out.println("imei="+parseImei(data1, 0, 9));
			
		}
		
}
