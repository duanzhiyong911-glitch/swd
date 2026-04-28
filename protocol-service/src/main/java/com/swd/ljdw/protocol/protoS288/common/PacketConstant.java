/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.common;

import com.swd.ljdw.protocol.constant.ImeiHead;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.NumberUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;

/**
 *  @author gsb
 *
 * @date 2020年4月15日  
 */
public class PacketConstant {
	/**开始码*/
	public static final byte[] START_CODE = {0x24,0x24};
	/**结束码*/
	public static final byte END_CODE = 0x0D;
	/**心跳*/         
	public static final int CMD_HEART = 0x21;  //暂不处理
	/**心跳扩展*/
	public static final int CMD_HEART_EX = 0x99;
	/**定位包*/
	public static final int CMD_POS = 0x80;
	/**定位包扩展*/
	public static final int CMD_POS_EX = 0x8E;
	/**数据补录*/
	public static final int CMD_ALARM = 0x82;
	/**调度短信*/
	public static final int CMD_TER_SMS = 0x84;
	/**车载设备版本数据*/
	public static final int CMD_TER_VERSIONS = 0x86;
	/**点名应答*/
	public static final int CMD_DM_RSP = 0x81;
	/**指令应答*/
	public static final int CMD_ORDER_RSP = 0x85;
	/**相关参数操作应答*/
	public static final int CMD_CS_RSP = 0x7d;
	/**通用应答*/
	public static final int CMD_COMM_RSP =  0x21;
	
	public static final int CMD_SMS_CONFIG = 0x7b;
	/**服务器向终端发送指令信息*/
	public static final int CMD_ORDER = 0x80;
	/**上传语音*/
	public static final int CMD_VOICE = 0x8D;
	
	public static final int CMD_PHONE_RSP = 0x91;
	/**基础包长度*/
	public static final int LEN_BASEPKG = 11;
	
	public static final int CMD_SCANNER = 0x94;

	public static final int CMD_CAMERA_REPLY = 0x56;
	public static final int CMD_CAMERA_UPLOAD = 0x57;

	public static final int CMD_PUNCH = 0x72;

	public static final int CMD_A1 = 0xA1;

	public static final AttributeKey<String> FILE_ID_ATTR_KEY = AttributeKey.valueOf("FILE_ID");

	public static final AttributeKey<Boolean> IS_SUPPLEMENT_ATTR_KEY = AttributeKey.valueOf("IS_SUPPLEMENT");

	public static final AttributeKey<String> CAPTURE_SER_NO = AttributeKey.valueOf("CAPTURE_SER_NO");

	public static final String FILE_ID_DELIMITER = "_";

	public static final ByteBuf RFID_END_SYMBOLS = Unpooled.wrappedBuffer(new byte[]{0x0d,0x2a});

    /// 解算过程，因为中间有一步是把十进制的2个数值转换成hex
    /// 那么最大应该是99即，hex:63
    /// 所以如果数字大于63 就一定是加了80
    /// 第二步减去了30，那么最大应该是69，即hex:45
    /// 第三步去掉了高四位，那么表示此处应该有5种可能性，取0
	public static String parseImei(byte[] data) {
		int simMask = 0;
		byte[] simTailByte = new byte[4];
		for(int i=0;i<=3;i++) {
			int simPaire = BitOperator.oneByteToInteger(data[i]);
			if(simPaire >= 0x80) {
				simTailByte[i] = BitOperator.integerTo1Byte(simPaire - 0x80);
				simMask |= 1<<(3-i);
			}else {
				simTailByte[i] = BitOperator.integerTo1Byte(simPaire);
			}
		}
//		simMask = 0x10 | simMask;
		simMask +=30;
		String imei = ImeiHead.BSJA5+simMask+NumberUtils.addZeroForNum(BitOperator.oneByteToInteger(simTailByte[0]), 2)
											+NumberUtils.addZeroForNum(BitOperator.oneByteToInteger(simTailByte[1]), 2)
											+NumberUtils.addZeroForNum(BitOperator.oneByteToInteger(simTailByte[2]), 2)
											+NumberUtils.addZeroForNum(BitOperator.oneByteToInteger(simTailByte[3]), 2);
		return imei;
	}
	
    /// 把本机号15853720371转为伪IP
    /// 1.去掉本机号第一位得到5853720371
    /// 2.前两位减去30得到2853720371
    /// 3.两位为1组转成HEX形式得到1C 35 48 03 47
    /// 4.再去掉第一位得到C 35 48 03 47
    /// 5.把第一位转成2进制得到1100
    /// 6.对应位数为1则加80H得到35+80  48+80  03  47
    /// 即得到B5 C8 03 47
	public static byte[] getIpBytes(String imei) {
		String sim = imei.replaceFirst(ImeiHead.BSJA5, "");
		int simMask = Integer.parseInt(sim.substring(0, 2)) -30;
		String simTail = sim.substring(2);
		byte[] simTailByte = new byte[4];
		for(int i=0;i<=3;i++) {
			int maskIndex = 3-i;
			int simPaire = Integer.parseInt(simTail.substring(2*i, 2*i+2));
			if(BitOperator.getBitAt(simMask, maskIndex)==1) {
				simTailByte[i] = BitOperator.integerTo1Byte(simPaire + 0x80);
			}else{
				simTailByte[i] = BitOperator.integerTo1Byte(simPaire);
			}
		}
		return simTailByte;
	}

}
