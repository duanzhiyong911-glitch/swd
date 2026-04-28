package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.FuelCellData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 * 燃料电池数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class FuelCellDataParser extends MsgDecoderBase {

    /**
     * 信息体长度
     */
    public static final int INFO_BODY_LENGTH = 17;
    /**
     * 燃料电池电压索引
     */
    private static final int FUEL_CELL_VOLTAGE_INDEX = 0;
    /**
     * 燃料电池电流索引
     */
    private static final int FUEL_CELL_CURRENT_INDEX = 2;
    /**
     * 燃料消耗率索引
     */
    private static final int FUEL_CONSUMPTION_RATE_INDEX = 4;
    /**
     * 燃料电池温度探针总数索引
     */
    private static final int TEMPERATURE_PROBE_COUNT_INDEX = 6;
    /**
     * 探针温度值索引
     */
    private static final int PROBE_TEMPERATURE_INDEX = 7;
    /**
     * 氢系统中最高温度索引
     */
    private static final int MAX_HYDROGEN_SYSTEM_TEMPERATURE_INDEX = 8;
    /**
     * 氢系统中最高温度探针代号索引
     */
    private static final int MAX_TEMPERATURE_PROBE_CODE_INDEX = 9;
    /**
     * 氢气最高浓度索引
     */
    private static final int MAX_HYDROGEN_CONCENTRATION_INDEX = 10;
    /**
     * 氢气最高浓度传感器代号索引
     */
    private static final int MAX_CONCENTRATION_SENSOR_CODE_INDEX = 12;
    /**
     * 氢气最高压力索引
     */
    private static final int MAX_HYDROGEN_PRESSURE_INDEX = 13;
    /**
     * 氢气最高压力传感器代号索引
     */
    private static final int MAX_PRESSURE_SENSOR_CODE_INDEX = 15;
    /**
     * 高压DC-DC状态索引
     */
    private static final int HIGH_VOLTAGE_DC_DC_STATUS_INDEX = 16;

    /**
     * 解析燃料电池数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        FuelCellData fuelCellData = parse(data, startIndex, typeByImei);
        msg.setFuelCellData(fuelCellData);
        return INFO_BODY_LENGTH;
    }

    /**
     * 解析燃料电池数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 燃料电池数据对象
     */
    public static FuelCellData parse(byte[] data, int startIndex, Terminal typeByImei) {
        FuelCellData fuelCellData = new FuelCellData();

        // 燃料电池电压 (2字节, 0.1V)
        fuelCellData
                .setFuelCellVoltage(BitOperator.parseIntFromBytes(data, startIndex + FUEL_CELL_VOLTAGE_INDEX, 2) * 0.1);

        // 燃料电池电流 (2字节, 0.1A)
        fuelCellData
                .setFuelCellCurrent(BitOperator.parseIntFromBytes(data, startIndex + FUEL_CELL_CURRENT_INDEX, 2) * 0.1);

        // 燃料消耗率 (2字节, 0.01L/100km)
        fuelCellData.setFuelConsumptionRate(
                BitOperator.parseIntFromBytes(data, startIndex + FUEL_CONSUMPTION_RATE_INDEX, 2) * 0.01);

        // 燃料电池温度探针总数 (1字节)
        fuelCellData.setTemperatureProbeCount(data[startIndex + TEMPERATURE_PROBE_COUNT_INDEX] & 0xFF);

        // 探针温度值 (1字节, 偏移量40℃，单位1℃)
        fuelCellData.setProbeTemperature(data[startIndex + PROBE_TEMPERATURE_INDEX] & 0xFF);

        // 氢系统中最高温度 (1字节, 偏移量40℃，单位1℃)
        fuelCellData.setMaxHydrogenSystemTemperature(data[startIndex + MAX_HYDROGEN_SYSTEM_TEMPERATURE_INDEX] & 0xFF);

        // 氢系统中最高温度探针代号 (1字节)
        fuelCellData.setMaxTemperatureProbeCode(data[startIndex + MAX_TEMPERATURE_PROBE_CODE_INDEX] & 0xFF);

        // 氢气最高浓度 (2字节, 1ppm)
        fuelCellData.setMaxHydrogenConcentration(
                BitOperator.parseIntFromBytes(data, startIndex + MAX_HYDROGEN_CONCENTRATION_INDEX, 2));

        // 氢气最高浓度传感器代号 (1字节)
        fuelCellData.setMaxConcentrationSensorCode(data[startIndex + MAX_CONCENTRATION_SENSOR_CODE_INDEX] & 0xFF);

        // 氢气最高压力 (2字节, 0.1MPa)
        fuelCellData.setMaxHydrogenPressure(
                BitOperator.parseIntFromBytes(data, startIndex + MAX_HYDROGEN_PRESSURE_INDEX, 2) * 0.1);

        // 氢气最高压力传感器代号 (1字节)
        fuelCellData.setMaxPressureSensorCode(data[startIndex + MAX_PRESSURE_SENSOR_CODE_INDEX] & 0xFF);

        // 高压DC-DC状态 (1字节)
        fuelCellData.setHighVoltageDcDcStatus(data[startIndex + HIGH_VOLTAGE_DC_DC_STATUS_INDEX] & 0xFF);

        return fuelCellData;
    }
}
