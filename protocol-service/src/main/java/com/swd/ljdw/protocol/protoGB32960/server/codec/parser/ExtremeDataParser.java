package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.ExtremeData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 * 极值数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class ExtremeDataParser extends MsgDecoderBase {
    /**
     * 信息体长度
     */
    public static final int INFO_BODY_LENGTH = 14;
    /**
     * 最高电压电池子系统号索引
     */
    private static final int MAX_VOLTAGE_BATTERY_SUBSYSTEM_NUMBER_INDEX = 0;
    /**
     * 最高电压电池单体代号索引
     */
    private static final int MAX_VOLTAGE_BATTERY_CODE_INDEX = 1;
    /**
     * 电池单体电压最高值索引
     */
    private static final int MAX_BATTERY_VOLTAGE_INDEX = 2;
    /**
     * 最低电压电池子系统号索引
     */
    private static final int MIN_VOLTAGE_BATTERY_SUBSYSTEM_NUMBER_INDEX = 4;
    /**
     * 最低电压电池单体代号索引
     */
    private static final int MIN_VOLTAGE_BATTERY_CODE_INDEX = 5;
    /**
     * 电池单体电压最低值索引
     */
    private static final int MIN_BATTERY_VOLTAGE_INDEX = 6;
    /**
     * 最高温度子系统号索引
     */
    private static final int MAX_TEMPERATURE_SUBSYSTEM_NUMBER_INDEX = 8;
    /**
     * 最高温度探针代号索引
     */
    private static final int MAX_TEMPERATURE_PROBE_CODE_INDEX = 9;
    /**
     * 最高温度值索引
     */
    private static final int MAX_TEMPERATURE_INDEX = 10;
    /**
     * 最低温度子系统号索引
     */
    private static final int MIN_TEMPERATURE_SUBSYSTEM_NUMBER_INDEX = 11;
    /**
     * 最低温度探针代号索引
     */
    private static final int MIN_TEMPERATURE_PROBE_CODE_INDEX = 12;
    /**
     * 最低温度值索引
     */
    private static final int MIN_TEMPERATURE_INDEX = 13;

    /**
     * 解析极值数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        ExtremeData extremeData = parse(data, startIndex, typeByImei);
        msg.setExtremeData(extremeData);
        return INFO_BODY_LENGTH;
    }

    /**
     * 解析极值数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 极值数据对象
     */
    public static ExtremeData parse(byte[] data, int startIndex, Terminal typeByImei) {
        ExtremeData extremeData = new ExtremeData();

        // 最高电压电池子系统号 (1字节)
        extremeData.setMaxVoltageBatterySubsystemNumber(
                data[startIndex + MAX_VOLTAGE_BATTERY_SUBSYSTEM_NUMBER_INDEX] & 0xFF);

        // 最高电压电池单体代号 (1字节)
        extremeData.setMaxVoltageBatteryCode(data[startIndex + MAX_VOLTAGE_BATTERY_CODE_INDEX] & 0xFF);

        // 电池单体电压最高值 (2字节, 0.001V)
        extremeData.setMaxBatteryVoltage(
                BitOperator.parseIntFromBytes(data, startIndex + MAX_BATTERY_VOLTAGE_INDEX, 2) * 0.001);

        // 最低电压电池子系统号 (1字节)
        extremeData.setMinVoltageBatterySubsystemNumber(
                data[startIndex + MIN_VOLTAGE_BATTERY_SUBSYSTEM_NUMBER_INDEX] & 0xFF);

        // 最低电压电池单体代号 (1字节)
        extremeData.setMinVoltageBatteryCode(data[startIndex + MIN_VOLTAGE_BATTERY_CODE_INDEX] & 0xFF);

        // 电池单体电压最低值 (2字节, 0.001V)
        extremeData.setMinBatteryVoltage(
                BitOperator.parseIntFromBytes(data, startIndex + MIN_BATTERY_VOLTAGE_INDEX, 2) * 0.001);

        // 最高温度子系统号 (1字节)
        extremeData.setMaxTemperatureSubsystemNumber(data[startIndex + MAX_TEMPERATURE_SUBSYSTEM_NUMBER_INDEX] & 0xFF);

        // 最高温度探针代号 (1字节)
        extremeData.setMaxTemperatureProbeCode(data[startIndex + MAX_TEMPERATURE_PROBE_CODE_INDEX] & 0xFF);

        // 最高温度值 (1字节, 偏移量40℃，单位1℃)
        extremeData.setMaxTemperature(data[startIndex + MAX_TEMPERATURE_INDEX] & 0xFF);

        // 最低温度子系统号 (1字节)
        extremeData.setMinTemperatureSubsystemNumber(data[startIndex + MIN_TEMPERATURE_SUBSYSTEM_NUMBER_INDEX] & 0xFF);

        // 最低温度探针代号 (1字节)
        extremeData.setMinTemperatureProbeCode(data[startIndex + MIN_TEMPERATURE_PROBE_CODE_INDEX] & 0xFF);

        // 最低温度值 (1字节, 偏移量40℃，单位1℃)
        extremeData.setMinTemperature(data[startIndex + MIN_TEMPERATURE_INDEX] & 0xFF);

        return extremeData;
    }
}
