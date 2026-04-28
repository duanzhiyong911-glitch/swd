package com.swd.ljdw.protocol.protoTK.common;

public class PacketConstant {
	
    public static final byte[] END_CODE = new byte[] { 0x3B };//";".getBytes("UTF-8")

    public static final int LEN_BASEPKG = 15;
    
    public static final int CMD_LOGIN_LEN = 25;

    public static final int CMD_DATA_MIN_LEN = 27;

    public static final int CMD_HEART_LEN = 15;

    /** 指令下发 */
    public static final int CMD_STRING = 0x15;

    public static final int CMD_ALARM = 0x26;
    
    /** 指令回复 */
    public static final int CMD_ORDER = 0x80;
    
    /** 语音上传 */
    public static final int CMD_VOICE = 0x8D;
    
}
