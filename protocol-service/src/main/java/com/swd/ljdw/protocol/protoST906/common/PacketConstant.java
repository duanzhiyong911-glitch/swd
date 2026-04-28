package com.swd.ljdw.protocol.protoST906.common;

import java.time.format.DateTimeFormatter;

public class PacketConstant {
    // 标识位
    public static final byte[] START_CODE = new byte[]{0x2A};//"*".getBytes("ASCII")

    public static final byte[] START_CODE_$ = new byte[]{0x24};//"$".getBytes("ASCII")

    public static final byte[] END_CODE = new byte[]{0x23};//"#".getBytes("ASCII")

    public static final String START_CODE_STR = "*";//

    public static final String END_CODE_STR = "#";//

    /** 指令命令字 */
    public static final String CMD = "CMD";


    public static final int LEN_BASEPKG = 2;

    public static final int CMD_POS_LEN = 47;
    /**
     * 登录信息
     */
    public static final int CMD_LOGIN = 0x01;

    /**
     * 定位数据---
     */
    public static final String CMD_POS = "V1";

    /**
     * 报警信息
     */
    public static final int CMD_ALARM = 0x04;


    /**
     * 心跳数据
     */
    public static final String CMD_HEARTBEAT = "R12";
    /**
     * 字符串信息
     */
    public static final String CMD_STRING = "V4";


    /**
     * 断油电CMD
     */
    public static final String CUT_OFF_FUEL_AND_POWER = "S20";

    /**
     * 设置速度CMD
     */
    public static final String SET_SPEED_LIMIT = "S14";


    /**
     * clean out alarm command
     */
    public static final String CLEAN_OUT_ALARM = "S17";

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

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyHHmmss");

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("ddMMyy");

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
