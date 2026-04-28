package com.swd.ljdw.protocol.protoBSJS05.common;


import com.swd.ljdw.protocol.constant.ImeiHead;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;

public class PacketConstant {
	
    // 该协议没有流水号的概念，定死0
    public static int SerNo = 0;

    public static byte[] START_CODE = new byte[] { 0x29, 0x29 };
    public static byte END_CODE = 0x0D;

    // 位置报文
    public static int CMD_POS = 0x80;
	// 盲区补传报文
	public static int CMD_POS_SUPPLEMENTARY = 0x8E;
    // 位置回应数据包
    public static int CMD_ORDER_RSP = 0x85;
    // 请求时间同步
    public static int CMD_GET_TIME = 0xD6;
    // 时间回应报文
    public static int CMD_GET_TIME_RSP = 0xD7;
    // 设置参数检测，3a回应
    public static int CMD_SETPARAM_CHECK = 0xd8;
	// 申请解析WIFI数据
	public static int CMD_WIFI_CHECK = 0xD9;
	// 申请解析WIFI数据和基站数据
	public static int CMD_WIFI_BASESTATION_CHECK = 0xDB;
    // 报文应答命令字
    public static int CMD_RSP = 0x21;
    // 设置终端定时定次回传
    public static int CMD_SET_POS_TT = 0x7b;
    
	// 平台短信控制
	// 1、批量<SPBSJ*P:123456*U:222.010.013.001,6666*A:CMNET*N:13418181818*R:0010,0600,1200,2300*C:150328093535*D:006*E:1000*G:00*W:T,1234567,
    //hhmm*K:100,30*L:0*Q:www.qq.com:6610*1X:192.168.011.011,6868>
	// [P:密码、U：UDP IP 及端口 、A：APN 、N：本机号码、R: 闹钟时间(时分,最多可设置 4 组)、C:校时时间(年月日时分秒)、D:
	// 设置定时回传时间、E: 设置发送条数、G: 防拆报警设置,W:星期与对应的时间点设置 K:设置蓝牙报警次数与间隔 L:蓝牙报警开关设置、
	// Q:域名、1X:备份 IP
	// 、W:星期与对应的时间点设置（<W:1,12,1200> 星期模式开启,星期一、星期二的中午 12 点唤醒）、*K:设置蓝牙报警次数与间隔,次数 2
	// 个字节(0-65535)单位:次, 间隔 2 字节(0-999)单位:分钟，*L:设置蓝牙报警开关 0:打开 1:关闭，]
	// 2、单个设置：<C:TIME> 申请校时命令、<D:xxx> 设置定时回传时间、<R:HHMM, HHMM...> 设置闹钟时间、<G:xx>
	// 设置防拆报警、<W:T,1234567,hhmm> 设置星期与对应的时间点
	// 3、查询：<CKBSJ>
	// 3、查询回应：<BSJ*U:222.010.013.001,6666*A:CMNET*N:13418181818*R:0010,0600,1200,2300*D:006*E:1000*G:00>（[P:密码、U：UDP
	// IP 及端口 、A：APN 、N： 本机号码、R: 闹钟时间(时分,最多可设置 4 组)、D: 设置定时回传时间、E: 设置发送条数、G: 防拆报警设置
	// W: 星期与对应的时间点 K:蓝牙报警次数与间隔 L:蓝牙报警开关]）
	 public static int CMD_SMS_ORDER = 0x3A;
    // 控制终端重启
    public static int CMD_CONTROL_REBOOT = 0x32;

    public static int INDEX_LEN = 3;// 长度的索引
    public static int INDEX_CMD = 2;
    public static int INDEX_CRC = -2;
    public static int INDEX_DATA = 9;// 数据开始索引
    public static int INDEX_TID = 5;//TID开始的索引

	// 扩展报警状态位2
	public static final int ATTACH_EXT_FLAG_C5 = 0x00C5;
	public static int CMD_EXT_ALARM_STATUS_2_LOCATION_STATUS_UNKNOW = 0;
	public static int CMD_EXT_ALARM_STATUS_2_LOCATION_STATUS_GPS = 1;
	public static int CMD_EXT_ALARM_STATUS_2_LOCATION_STATUS_WIFI = 2;

	// GSM小区信息（单基站）
	public static final int ATTACH_EXT_FLAG_24 = 0x0024;
	// GSM小区信息（多基站2G）
	public static final int ATTACH_EXT_FLAG_A9 = 0x00A9;
	// GSM小区信息（单基站4G）
	public static final int ATTACH_EXT_FLAG_D8 = 0x00D8;

	// Wifi信息点
	public static final int ATTACH_EXT_FLAG_B9 = 0x00B9;

    // 基础包的长度
    public static int LEN_BASEPKG = 11;
    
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
	
    public static void main(String[] args) {
		System.out.println(parseImei(HexStringUtils.hexString2Bytes("8B1F04AB")));
		System.out.println(HexStringUtils.toHexString(getIpBytes("860013911310443")));
	}
	
}
