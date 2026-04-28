package com.swd.ljdw.protocol.protoHC11.common;

import java.util.Arrays;
import java.util.List;

public class PackageConstant {
    public static final byte[] START_CODE = new byte[]{0x79, 0x79};
    public static final byte[] END_CODE = new byte[]{0x0D, 0x0A};

    public static final String HC11_FIRM = "3G";
    public static final String STR_START_CODE_EX = "[";
    public static final String STR_END_CODE = "]";
    /**
     * 设备申请校时
     **/
    public static final String HC11_TIMING_MSG_ID = "GS1";

    /**
     * 设备申请校时
     **/
    public static final String HC11_TIMING_RESP_MSG_ID = "GS";


    /**
     * 终端心跳
     **/
    public static final String HC11_ICCID_MSG_ID = "CCID";

    /**
     * 终端心跳
     **/
    public static final String HC11_HEART_BEAT_MSG_ID = "LK";

    /**
     * 终端心跳
     **/
    public static final String HC11_HEART_BEAT_MSG_ID_EXT = "LK2";

    /**
     * 盲区补传
     */
    public static final String HC11_REPAIR_SEND_MSG_ID = "UD2";

    /**
     * 设备上传定位包[基站或GPS]
     */
    public static final String HC11_POSITION_MSG_ID = "UD";

    /**
     * 报警包
     */
    public static final String HC11_ALARM_MSG_ID = "AL";
    /**
     * 状态同步
     */
    public static final String HC11_STATE_SYNC_MSG_ID = "STU";

    /**
     * 响应
     */
    public static final String HC11_COMMAND_RESP_MSG_ID = "HC11_COMMAND_RESP";

    /**
     * 录音msgId
     **/
    public static final String HC11_VOICE_MSG_ID = "0X8E";

    /**
     * 设备指令回复列表msgId
     */
    public static final List<String> HC11_COMMAND_REPLY_LIST = Arrays.asList("UPLOAD", "CR", "AMIC", "CLOSEMODE", "RESET", "SOS",
            "SHAVE", "TC", "FLIGHT", "RECTM", "TAPE", "FIND", "POWEROFF", "VERNO", "SOSSMS","M1");


}