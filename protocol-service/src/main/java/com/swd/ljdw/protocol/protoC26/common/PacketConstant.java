package com.swd.ljdw.protocol.protoC26.common;

public class PacketConstant {
    // 标识位

    public static final byte[] START_CODE = {0x67, 0x67};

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
    public static final int CMD_HEART_BEAT_EX = 0x07;

    /**字符串信息*/
    public static final int CMD_STRING = 0x15;

    /**
     * 基础包长度
     */
    public static final int LEN_BASEPKG = 7;

    /**服务器向终端发送指令信息---*/
    /**下发指令*/
    public static final int CMD_ORDER = 0x80;

    public static final int INFORMATION_MARK = 0x01;
    public static final int CMD_FLOW_ID = 0xFFFF;

    //语言
    public static final int CMD_LANG_81 = 0x81;
    public static final int CMD_LANG_82 = 0x82;
}
