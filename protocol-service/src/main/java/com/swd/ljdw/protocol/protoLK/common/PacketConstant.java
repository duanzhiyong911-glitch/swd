package com.swd.ljdw.protocol.protoLK.common;

public class PacketConstant {
    // 标识位
    public static final byte[] START_CODE = new byte[]{0x2A};//"*".getBytes("ASCII")

    public static final byte[] START_CODE_$ = new byte[]{0x24};//"$".getBytes("ASCII")

    public static final byte[] END_CODE = new byte[]{0x23};//"#".getBytes("ASCII")
    public static final String END_CODE_STR = "#";//

    public static final int LEN_BASEPKG = 2;

    public static final int CMD_POS_LEN = 47;
    /**
     * 登录信息
     */
    public static final int CMD_LOGIN = 0x01;

    /**
     * 定位数据---
     */
    public static final int CMD_POS = 0x02;

    /**
     * 报警信息
     */
    public static final int CMD_ALARM = 0x04;

    /**
     * 心跳数据
     */
    public static final String CMD_HEARTBEAT = "V1";
    /**
     * 字符串信息
     */
    public static final String CMD_STRING = "V4";

    /**
     * 有效数据包标识
     */
    public static final String VALID_DATA_FLAG = "A";
    /**
     * 无效数据包标识
     */
    public static final String INVALID_DATA_FLAG = "V";

    //imei开头
    public static final String IMEI_HEAD = "86000";

    public static String parseImei(String imei) {
        return IMEI_HEAD + imei;
    }

    public static String removeImeiPrefix(String imei) {
        if (imei.startsWith(IMEI_HEAD)) {
            return imei.replace(IMEI_HEAD, "");
        }
        return imei;
    }
}
