package com.swd.ljdw.multimedia.constant;

/**
 * 视频相关操作文本定义命令字
 */
public class VideoParamNameConstant {

    /**
     * RTVS通用视频指令请求控制参数
     */
    public static final String V5_REAL_TIME_VIDEO = "VIDEO*RTVS*REQUEST#";

    /**
     * 实时视频请求参数
     */
    public static final String V5_REAL_VIDEO = "VIDEO*REAL*REQUEST#";

    /**
     * 回放视频请求参数
     */
    public static final String V5_PLAY_BACK_VIDEO = "VIDEO*PLAYBACK*REQUEST#";

    /**
     * 实时视频控制参数
     */
    /**
     * 实时音视频传输控制-适用自研流媒体服务器
     */
    public static final String VIDEO_REAL_CONTROLLER = "VIDEO*REAL*CONTROLLER#";

    /**
     * 回放视频控制参数
     */
    /**
     * 远程录像回放控制--适用自研流媒体服务器
     */
    public static final String INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER = "VIDEO*PLAYBACK*REQUEST*CONTROLLER#";

    /**
     * 暂停/恢复视频流
     */
    @Deprecated
    public static final String INSTRUCTIONS_VIDEO_PLAYBACK_PAUSE = "VIDEO*PLAYBACK*PAUSE#";

    /**
     * 终端读播
     */
    public static final String INSTRUCTIONS_VIDEO_TTS = "txtAudioMsg,1,";

}
