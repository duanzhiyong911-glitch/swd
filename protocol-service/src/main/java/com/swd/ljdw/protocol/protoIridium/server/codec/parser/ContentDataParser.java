package com.swd.ljdw.protocol.protoIridium.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.protoIridium.entity.ContentData;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author ch
 */
@Slf4j
public class ContentDataParser extends MsgDecoderBase {
    /**
     * header 索引
     */
    public static final int HEADER_INDEX = 0;
    /**
     * header 长度
     */
    public static final int HEADER_LENGTH = 1;
    /**
     * 命令码索引
     */
    public static final int COMMAND_CODE_INDEX = HEADER_INDEX + HEADER_LENGTH;
    /**
     * 命令码长度
     */
    public static final int COMMAND_CODE_LENGTH = 1;
    /**
     * 日期索引
     */
    public static final int DATE_TIME_INDEX = COMMAND_CODE_INDEX + COMMAND_CODE_LENGTH;
    /**
     * 日期长度
     */
    public static final int DATE_TIME_LENGTH = 5;
    /**
     * 纬度索引
     */
    public static final int LATITUDE_INDEX = DATE_TIME_INDEX + DATE_TIME_LENGTH;
    /**
     * 纬度长度
     */
    public static final int LATITUDE_LENGTH = 3;
    /**
     * 经度索引
     */
    public static final int LONGITUDE_INDEX = LATITUDE_INDEX + LATITUDE_LENGTH;
    /**
     * 经度长度
     */
    public static final int LONGITUDE_LENGTH = 3;
    /**
     * 速度索引
     */
    public static final int SPEED_INDEX = LONGITUDE_INDEX + LONGITUDE_LENGTH;
    /**
     * 速度长度
     */
    public static final int SPEED_LENGTH = 1;
    /**
     * 方向索引
     */
    public static final int DIRECTION_INDEX = SPEED_INDEX + SPEED_LENGTH;
    /**
     * 方向长度
     */
    public static final int DIRECTION_LENGTH = 1;
    /**
     * 报警1索引
     */
    public static final int ALARM1_INDEX = DIRECTION_INDEX + DIRECTION_LENGTH;
    /**
     * 报警1长度
     */
    public static final int ALARM1_LENGTH = 1;
    /**
     * 报警2索引
     */
    public static final int ALARM2_INDEX = ALARM1_INDEX + ALARM1_LENGTH;
    /**
     * 报警2长度
     */
    public static final int ALARM2_LENGTH = 1;
    /**
     * AD值索引
     */
    public static final int AD_VALUE_INDEX = ALARM2_INDEX + ALARM2_LENGTH;
    /**
     * AD值长度
     */
    public static final int AD_VALUE_LENGTH = 1;

    /**
     * 解析内容数据
     *
     * @param data
     * @return
     */
    public static ContentData parse(byte[] data) {
        if (data == null || data.length < 2) {
            return ContentData.builder().build();
        }
        ContentData.ContentDataBuilder builder = ContentData.builder();
        try {
            // 最小长度校验：至少要有日期时间长度字节
            if (data.length < DATE_TIME_INDEX + DATE_TIME_LENGTH) {
                log.warn("ContentData 长度不足，data.length = {}", data == null ? 0 : data.length);
                return ContentData.builder().isValidPacket(false).build();
            }

            String dataTime = parseDateTime(data, DATE_TIME_INDEX);

            // 纬度: LATITUDE_LENGTH字节，高位为符号位(1 = South, 0 = North)，单位 0.0001度
            String latitudeStr = null;
            if (data.length >= LATITUDE_INDEX + LATITUDE_LENGTH) {
                latitudeStr = parseCoordinate3BytesToString(data, LATITUDE_INDEX);
            }

            // 经度: LONGITUDE_LENGTH字节，高位为符号位(1 = West, 0 = East)，单位 0.0001度
            String longitudeStr = null;
            if (data.length >= LONGITUDE_INDEX + LONGITUDE_LENGTH) {
                longitudeStr = parseCoordinate3BytesToString(data, LONGITUDE_INDEX);
            }

            // 速度: SPEED_LENGTH字节 (单位协议未明确，直接取整数字符串)
            String speedStr = null;
            if (data.length >= SPEED_INDEX + SPEED_LENGTH) {
                speedStr = String.valueOf(BitOperator.oneByteToInteger(data[SPEED_INDEX]));
            }

            // 方向: DIRECTION_LENGTH字节
            Integer direction = null;
            if (data.length >= DIRECTION_INDEX + DIRECTION_LENGTH) {
                direction = BitOperator.oneByteToInteger(data[DIRECTION_INDEX]);
            }
            Set<Integer> alarmSet = new HashSet<>();
            Set<Integer> statusSet = new HashSet<>();
            Map<String, String> exDataMap = new HashMap<>();
            // 报警: 合并 Alarm1(ALARM1_LENGTH byte) 和 Alarm2(ALARM2_LENGTH byte)
            parseAlarmSet(data, alarmSet, statusSet, exDataMap);
            // 电量电压解析
            parseVoltage(data, exDataMap);
            return builder.isValidPacket(true)
                    .dataTime(dataTime)
                    .latitude(latitudeStr)
                    .longitude(longitudeStr)
                    .speed(speedStr)
                    .direction(direction)
                    .exDataMap(exDataMap)
                    .alarmSet(alarmSet)
                    .statusSet(statusSet)
                    .build();
        } catch (Exception e) {
            log.error("解析 ContentData 出错: {}", e.getMessage(), e);
            return ContentData.builder().build();
        }
    }

    private static void parseVoltage(byte[] data, Map<String, String> exDataMap) {
        // AD value: AD_VALUE_LENGTH byte (终端状态/AD值)
        // 协议说明：最高位为类型位（D7），1 = 外接电压（低7位为电压值，单位：V），0 = 内置电池电量百分比（低7位为百分比）

        if (data.length >= AD_VALUE_INDEX + AD_VALUE_LENGTH) {
            byte adByte = data[AD_VALUE_INDEX];
            // 判断是外接电压还是电量
            int msb = BitOperator.getBitAt(new byte[]{adByte}, 7);
            int value = BitOperator.getBitRange(new byte[]{adByte}, 0, 6);
            if (msb == 1) {
                // 外接电压：低7位为电压值（V），转换为毫伏存储
                exDataMap.put(LocationEumDef.Ext_Voltage, String.valueOf(value * 1000));
            } else {
                // 内置电池电量百分比
                exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(value));
            }
        }
    }

    /**
     * 解析时间
     *
     * @param data
     * @param dateIndex
     * @return
     */
    private static String parseDateTime(byte[] data, int dateIndex) {
        final int DATETIME_LEN = 5;
        byte[] datetimeBytes = BitOperator.getByteRange(data, dateIndex, DATETIME_LEN);
        int dateRaw = (int) BitOperator.getBitRangeLong(datetimeBytes, 20, 39);
        int timeRaw = (int) BitOperator.getBitRangeLong(datetimeBytes, 0, 19);

        int day = dateRaw % 100;
        int month = (dateRaw / 100) % 100;
        int year = dateRaw / 10000;
        String datePart = String.format("%02d-%02d-%02d", year + 2000, month, day);

        int hour = timeRaw / 10000;
        int minute = (timeRaw / 100) % 100;
        int second = timeRaw % 100;
        String timePart = String.format("%02d:%02d:%02d", hour, minute, second);
        return datePart + " " + timePart;
    }

    /**
     * 解析经纬度坐标
     *
     * @param data
     * @param startIndex
     * @return
     */
    private static String parseCoordinate3BytesToString(byte[] data, int startIndex) {
        int raw = BitOperator.parseIntFromBytes(data, startIndex, 3);
        boolean negative = (raw & 0x800000) != 0;
        int value = raw & 0x7FFFFF;
        double coord = value / 10000.0;
        if (negative) coord = -coord;
        return String.format("%.4f", coord);
    }

    /**
     * 解析报警信息（按照协议，D0..D7 表示字节中的各个位，0 为最低位）
     *
     * @param data      原始字节数组
     * @param alarmSet  输出：解析到的报警类型集合（使用 AlarmTypeConstant 常量）
     * @param statusSet 输出：解析到的状态类型集合（使用 AlarmTypeConstant 常量表示状态）
     * @param exDataMap 输出：解析到的扩展字段（如充电类型、GPS 状态等），以字符串形式存放
     */
    private static void parseAlarmSet(byte[] data, Set<Integer> alarmSet, Set<Integer> statusSet, Map<String, String> exDataMap) {
        if (data == null) {
            return;
        }
        // 解析 Alarm1 字节（如果存在）
        if (data.length >= ALARM1_INDEX + ALARM1_LENGTH) {
            byte[] alarm1Bytes = BitOperator.getByteRange(data, ALARM1_INDEX, ALARM1_LENGTH);
            // D7: 拆机
            if (BitOperator.getBitAt(alarm1Bytes, 7) == 1) {
                alarmSet.add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
            }
            // D6: SOS
            if (BitOperator.getBitAt(alarm1Bytes, 6) == 1) {
                alarmSet.add(AlarmTypeConstant.ALARM_TYPE_SOS);
            }
            // D5: 落水
            if (BitOperator.getBitAt(alarm1Bytes, 5) == 1) {
                alarmSet.add(AlarmTypeConstant.ALARM_TYPE_FALL_INTO_WATER);
            }
            // D4-D3: 充电状态（两位：D4 为高位，D3 为低位）
            int chargeBits = BitOperator.getBitRange(alarm1Bytes, 3, 4); // 0..3
            // 按协议：11=接线充电, 10=USB充电, 01=太阳能充电, 00=未充电
            switch (chargeBits) {
                case 3:
                    exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_1);
                    break;
                case 2:
                    exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_2);
                    break;
                case 1:
                    exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_3);
                    break;
            }

            // D2-D1: GPS 状态（两位，D2 为高位，D1 为低位）
            int gpsBits = BitOperator.getBitRange(alarm1Bytes, 1, 2);
            // 协议：11=located, 00=not locate, 01=gps error
//            String gpsState;
//            if (gpsBits == 3) {
//                gpsState = "located";
//            } else if (gpsBits == 0) {
//                gpsState = "not_locate";
//            } else {
//                gpsState = "error";
//            }
//            exDataMap.put("gpsState", gpsState);


            // D0: 外电断电报警（示例映射为外电低电/断电报警）
            if (BitOperator.getBitAt(alarm1Bytes, 0) == 1) {
                alarmSet.add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
            }
        }

        // 解析 Alarm2 字节（如果存在）
        if (data.length >= ALARM2_INDEX + ALARM2_LENGTH) {
            byte[] alarm2Bytes = BitOperator.getByteRange(data, ALARM2_INDEX, ALARM2_LENGTH);

            // D6: 内置电池低电报警（示例映射为 ALARM_TYPE_POWER_LACK）
            if (BitOperator.getBitAt(alarm2Bytes, 6) == 1) {
                alarmSet.add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
            }

            // D5: ACC 状态（1 为 ACC ON）
            if (BitOperator.getBitAt(alarm2Bytes, 5) == 1) {
                exDataMap.put(LocationEumDef.Ext_Acc_Status, "1");
            } else {
                exDataMap.put(LocationEumDef.Ext_Acc_Status, "0");
            }
            // D4: 断油电状态（1 为断油电）
            if (BitOperator.getBitAt(alarm2Bytes, 4) == 1) {
                statusSet.add(PositionStatus.STATUS_CUT_OFF);
                exDataMap.put(LocationEumDef.EXT_OIL_ELECTRICITY_STATUS, LocationEumDef.EXT_OIL_ELECTRICITY_OFF.toString());
            } else {
                exDataMap.put(LocationEumDef.EXT_OIL_ELECTRICITY_STATUS, LocationEumDef.EXT_OIL_ELECTRICITY_ON.toString());
            }
        }
    }
    public static void parseDoorStatus(ContentData contentData, byte[] data, String consumeSwitchSignal) {
        if (StringUtil.isBlank(consumeSwitchSignal)) {
            return;
        }
        byte[] alarm2Bytes = BitOperator.getByteRange(data, ALARM2_INDEX, ALARM2_LENGTH);
        String[] lines = consumeSwitchSignal.split(",");
        for (String line : lines) {
            String[] consumeSwitch = line.split(":");
            // D3: 门开关状态（1 为门开）
            if (BitOperator.getBitAt(alarm2Bytes, 3) == 1) {
                if (consumeSwitch.length == 2 && consumeSwitch[1].equals(RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR)){
                    contentData.getExDataMap().put(RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR, "1");
                }
            } else {
                if (consumeSwitch.length == 2 && consumeSwitch[1].equals(RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR)){
                    contentData.getExDataMap().put(RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR, "0");
                }
            }
        }
    }

}
