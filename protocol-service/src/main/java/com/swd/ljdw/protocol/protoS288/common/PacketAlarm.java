package com.swd.ljdw.protocol.protoS288.common;

import com.swd.ljdw.protocol.constant.RedisConstant;
import org.apache.commons.collections4.map.MultiKeyMap;

import java.util.*;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/7/25 20:31
 */
public class PacketAlarm {

    /**
     * S208终端信息告警位
     */
    public static MultiKeyMap<Integer, Integer> bitAlarmS208Map = new MultiKeyMap<>();

    /**
     * 车门/AC报警位对应检测线，不做实际报警类型
     */
    public static final Integer ALARM_LINE_1 = 1;
    public static final Integer ALARM_LINE_2 = 2;
    public static final Integer ALARM_LINE_3 = 3;

    public static final Map<String, Integer> ALARM_LINE_MAP = new HashMap<>();

    static {
        ALARM_LINE_MAP.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1, ALARM_LINE_1);
        ALARM_LINE_MAP.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE2, ALARM_LINE_2);
        ALARM_LINE_MAP.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE3, ALARM_LINE_3);

        // 实际是车门/AC状态，0表示ON，1表示OFF
        bitAlarmS208Map.put(0x40, ALARM_LINE_1, 0);
        bitAlarmS208Map.put(0x40, ALARM_LINE_2, 0);
        bitAlarmS208Map.put(0x40, ALARM_LINE_3, 0);

        bitAlarmS208Map.put(0x41, ALARM_LINE_1, 0);
        bitAlarmS208Map.put(0x41, ALARM_LINE_2, 0);
        bitAlarmS208Map.put(0x41, ALARM_LINE_3, 1);

        bitAlarmS208Map.put(0x42, ALARM_LINE_1, 0);
        bitAlarmS208Map.put(0x42, ALARM_LINE_2, 1);
        bitAlarmS208Map.put(0x42, ALARM_LINE_3, 0);

        bitAlarmS208Map.put(0x43, ALARM_LINE_1, 0);
        bitAlarmS208Map.put(0x43, ALARM_LINE_2, 1);
        bitAlarmS208Map.put(0x43, ALARM_LINE_3, 1);

        bitAlarmS208Map.put(0x44, ALARM_LINE_1, 1);
        bitAlarmS208Map.put(0x44, ALARM_LINE_2, 0);
        bitAlarmS208Map.put(0x44, ALARM_LINE_3, 0);

        bitAlarmS208Map.put(0x45, ALARM_LINE_1, 1);
        bitAlarmS208Map.put(0x45, ALARM_LINE_2, 0);
        bitAlarmS208Map.put(0x45, ALARM_LINE_3, 1);

        bitAlarmS208Map.put(0x46, ALARM_LINE_1, 1);
        bitAlarmS208Map.put(0x46, ALARM_LINE_2, 1);
        bitAlarmS208Map.put(0x46, ALARM_LINE_3, 0);

        bitAlarmS208Map.put(0x47, ALARM_LINE_1, 1);
        bitAlarmS208Map.put(0x47, ALARM_LINE_2, 1);
        bitAlarmS208Map.put(0x47, ALARM_LINE_3, 1);
    }

}
