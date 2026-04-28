package com.swd.ljdw.protocol.protoCoBan.common;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ch
 * @since 2024/8/12
 */
public class PackageConstant {
    /**
     * 分隔符
     */
    public static final String[] CHARACTER_DELIMITERS = new String[]{"\r\n", "\n", ";", "*"};

    /**
     * 回复前缀
     **/
    public static final String RESP_PREFIX = "**";

    /**
     * 终端心跳
     **/
    public static final String HEART_BEAT = "heart_beat";

    /**
     * 终端注册
     **/
    public static final String REGISTER = "register";

    /**
     * OBD
     **/
    public static final String OBD = "OBD";

    /**
     * PHOTO
     **/
    public static final String PHOTO = "Photo";


    public static final String STATUS = "Status";

    /**
     * COMMAND_REPLY
     **/
    public static final String COMMAND_REPLY = "command_reply";
    // 立即定位指令回复
    public static final String TRACKER_KEYWORD = "tracker";

    /**
     * COMMAND_REPLY
     **/
    public static final List<String> COMMAND_REPLY_LIST = Arrays.asList("mt", "lt", "jt", "kt", "et","xtime","angle","switchcollision","switchsharpturn",
            "switchaccelerate","switchbrake","hornswitch","ht","it","switchbrake","sharp turn","it","listenvoice");

    // 特殊处理立即定位指令回复
    public static final String positioningCommandRegex = "\\*\\*,imei:\\d{15},B";
    /**
     * POSITION
     **/
    public static final String POSITION = "position";

    public static final Map<String, Integer> KEYWORDS_MAPPING_ALARM = new HashMap<>();

    static {
        // sos报警
        KEYWORDS_MAPPING_ALARM.put("help me", AlarmTypeConstant.ALARM_TYPE_SOS);
        // 震动
        KEYWORDS_MAPPING_ALARM.put("sensor alarm", AlarmTypeConstant.ALARM_TYPE_SHAKING);
        // 低电报警
        KEYWORDS_MAPPING_ALARM.put("low battery", AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
        // 移动报警
        KEYWORDS_MAPPING_ALARM.put("move", AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
        // 超速报警
        KEYWORDS_MAPPING_ALARM.put("speed", AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
        // 断电报警
        KEYWORDS_MAPPING_ALARM.put("ac alarm", AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
        // 开门报警
        KEYWORDS_MAPPING_ALARM.put("door alarm", AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
        // 碰撞报警
        KEYWORDS_MAPPING_ALARM.put("collision", AlarmTypeConstant.ALARM_TYPE_CRASH);
        // 急转弯报警
        KEYWORDS_MAPPING_ALARM.put("sharp turn", AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
    }

}
