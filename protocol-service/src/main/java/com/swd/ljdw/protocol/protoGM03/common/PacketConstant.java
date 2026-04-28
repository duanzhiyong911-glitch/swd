package com.swd.ljdw.protocol.protoGM03.common;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月10日 下午2:04:16
*/  
public class PacketConstant {
	public static final byte[] START_CODE = new byte[] { 0x67, 0x67 };
	
    public static final int CMD_LOGIN = 0x01;
    public static final int CMD_GPS_INFO = 0x02;// 不用必须应答
    /// <summary>
    /// 数据体2字节
    /// 第0位	
    /// 0：GPS未定位
    /// 1：GPS已定位
    /// 第1，2位	
    /// 10:ACC OFF
    /// 11:ACC ON
    /// 00:无此状态
    /// 第3,4位	
    /// 10:撤防
    /// 11:设防
    /// 00:无此状态
    /// 第5，6位	
    /// 10:油电断开
    /// 11:油电接通
    /// 00:无此状态
    /// 第7，8位	
    /// 10:充电器未插入
    /// 11:充电器插入
    /// 00:无此状态
    /// </summary>
    public static final int CMD_HEART = 0x03;
    public static final int CMD_ALARM = 0x04;
    public static final int CMD_TER_STATUS = 0x05;
    public static final int CMD_SMS_UPLOAD = 0x06;
    public static final int CMD_HEART_EX = 0x07;
    public static final int CMD_SYNC_TIME = 0x08;
    public static final int CMD_ICCID_UPLOAD = 0x09;

    /** 下发 回复 协议ID相同 */
    public static final int CMD_ORDER = 0x80;// 没有应答
    public static final int CMD_SMS_ORDER_DOWN = 0x81;
    public static final int CMD_LBS_UPLOAD = 0x91;//基站辅助定位

    public static final int CMD_ORDER_VOICE_START = 0x0A;
    public static final int CMD_ORDER_VOICE_END = 0x0B;
    public static final int CMD_VOICE_UPLOAD = 0x0C;

    /// “信息序列号” 到 “信息内容” 
    public static final int INDEX_LEN = 3;// 长度的索引
    public static final int INDEX_CMD = 2;
    public static final int INDEX_SERNO = 5; // 序列号的索引
    public static final int INDEX_DATA = 7;
    /**基础包的长度*/
    public static final int LEN_BASEPKG = 7;
}
