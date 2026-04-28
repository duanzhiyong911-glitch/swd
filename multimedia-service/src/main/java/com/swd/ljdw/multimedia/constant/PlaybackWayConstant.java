package com.swd.ljdw.multimedia.constant;

import java.util.HashMap;
import java.util.Map;

/**
 * 视频回放请求，回放方式
 * @author zcone
 */
public class PlaybackWayConstant {

    /** 正常回放 */
    public static final Integer PLAYBACK_WAY_PLAY = 0;
    /** 快进回放 */
    public static final Integer PLAYBACK_WAY_FAST_FORWARD = 1;
    /** 关键帧快退回放 */
    public static final Integer PLAYBACK_WAY_KEYFRAME_REWIND = 2;
    /** 关键帧播放 */
    public static final Integer PLAYBACK_WAY_KEYFRAME = 3;
    /** 单帧上传 */
    public static final Integer PLAYBACK_WAY_SINGLE_FRAME_UPLOAD = 4;

    /**
     * 视频回放请求和控制，两个的回放方式在协议上不一样，这里作关联
     */
    public static Map<Integer, Integer> playbackRequestAndControlRelationMap = new HashMap<>();

    static {
        playbackRequestAndControlRelationMap.put(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_PLAY, PLAYBACK_WAY_PLAY);
        playbackRequestAndControlRelationMap.put(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_FAST_FORWARD, PLAYBACK_WAY_FAST_FORWARD);
        playbackRequestAndControlRelationMap.put(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_KEYFRAME_REWIND, PLAYBACK_WAY_KEYFRAME_REWIND);
        playbackRequestAndControlRelationMap.put(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_KEYFRAME, PLAYBACK_WAY_KEYFRAME);
    }


}
