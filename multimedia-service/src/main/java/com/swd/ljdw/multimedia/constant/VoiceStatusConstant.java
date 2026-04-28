package com.swd.ljdw.multimedia.constant;

/**
 * @Description 录音状态
 * @Author ZCone
 * @Since 2023/2/15 15:48
 */
public class VoiceStatusConstant {

    /** 关闭 */
    public static final Integer VOICE_CLOSE = 0;

    /** 智能录音开启 */
    public static final Integer SMART_VOICE_OPEN = 1;

    /** 自动录音开启 */
    public static final Integer AUTO_VOICE_OPEN = 2;

    /** 手动录音中 */
    public static final Integer MANUAL_VOICE_RECORDING = 3;

    /** 智能录音关闭（目前统一用0返回，这里仅做标识） */
    public static final Integer SMART_VOICE_CLOSE = 4;

    /** 自动录音关闭（目前统一用0返回，这里仅做标识） */
    public static final Integer AUTO_VOICE_CLOSE = 5;

    /** 智能录音请求中 */
    public static final Integer SMART_VOICE_REQUESTING = 6;

    /** 自动录音请求中 */
    public static final Integer AUTO_VOICE_REQUESTING = 7;

    /** 手动录音请求中 */
    public static final Integer MANUAL_VOICE_REQUESTING = 8;

    /**
     * 录音中的状态值redis key
     */
    public static String voice_status = "voice_recording_";

}
