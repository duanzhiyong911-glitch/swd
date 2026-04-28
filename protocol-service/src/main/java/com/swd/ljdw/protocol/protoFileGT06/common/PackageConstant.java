/**
 *
 */
package com.swd.ljdw.protocol.protoFileGT06.common;

/**
 *  @author gsb
 *
 * @date 2020年1月14日
 */
public class PackageConstant {

    /**起始位*/
    public static final byte[] START_CODE = {0x78, 0x78};

    public static final byte[] START_CODE_EX = {0x79, 0x79};
    /**结束位*/
    public static final byte[] END_CODE = {0x0D, 0x0A};

    /**登录信息*/
    public static final int CMD_LOGIN = 0x01;

    /**录音信息*/
    public static final int CMD_VOICE_UPLOAD_EX = 0x8D;

    /**录音信息*/
    public static final int CMD_BIG_VOICE_UPLOAD_EX = 0x8F;

    /**状态信息*/
    public static final int CMD_STATUS = 0x13;
    /**基础包长度*/
    public static final int LEN_BASEPKG = 10;
    /**字符串信息*/
    public static final int CMD_STRING = 0x15;
}
