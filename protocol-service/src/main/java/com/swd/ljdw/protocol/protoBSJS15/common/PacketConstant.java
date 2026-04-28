package com.swd.ljdw.protocol.protoBSJS15.common;

public class PacketConstant {
	
    public static final byte[] START_CODE = new byte[] { 0x78, 0x78 };
    public static final byte[] START_CODE_EX = new byte[] { 0x79, 0x79 };
    public static final byte[] END_CODE = new byte[] { 0x0D, 0x0A };

    public static final int LEN_BASEPKG = 11;
    
    public static final int CMD_LOGIN = 0x01;

    public static final int CMD_POS = 0x22;

    public static final int CMD_STATUS = 0x13;

    /** 指令下发 */
    public static final int CMD_ORDER = 0x80;

    public static final int CMD_ALARM = 0x26;
    
    /** 指令回复 */
    public static final int CMD_STRING = 0x15;
    
    /** 语音上传 */
    public static final int CMD_VOICE = 0x8D;
    
}
