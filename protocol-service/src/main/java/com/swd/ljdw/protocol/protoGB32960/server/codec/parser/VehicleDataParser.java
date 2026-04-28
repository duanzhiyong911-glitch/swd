package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.protoGB32960.entity.VehicleData;
import com.swd.ljdw.protocol.util.BitOperator;

import java.math.BigDecimal;
import java.util.ArrayList;

/**
 * 整车数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class VehicleDataParser extends MsgDecoderBase {

    /**
     * 信息体长度
     */
    public static final int INFO_BODY_LENGTH = 20;

    /**
     * 车辆状态索引
     */
    private static final int VEHICLE_STATUS_INDEX = 0;
    /**
     * 充电状态索引
     */
    private static final int CHARGE_STATUS_INDEX = 1;
    /**
     * 运行模式索引
     */
    private static final int RUNNING_MODE_INDEX = 2;
    /**
     * 车速索引
     */
    private static final int SPEED_INDEX = 3;
    /**
     * 累计里程索引
     */
    private static final int TOTAL_MILEAGE_INDEX = 5;
    /**
     * 总电压索引
     */
    private static final int TOTAL_VOLTAGE_INDEX = 9;
    /**
     * 总电流索引
     */
    private static final int TOTAL_CURRENT_INDEX = 11;
    /**
     * SOC索引
     */
    private static final int SOC_INDEX = 13;
    /**
     * DC-DC状态索引
     */
    private static final int DC_DC_STATUS_INDEX = 14;
    /**
     * 档位索引
     */
    private static final int GEAR_INDEX = 15;
    /**
     * 绝缘电阻索引
     */
    private static final int INSULATION_RESISTANCE_INDEX = 16;

    /**
     * 解析整车数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        VehicleData vehicleData = new VehicleData();

        // 车辆状态 (1字节)
        vehicleData.setVehicleStatus(BitOperator.oneByteToInteger(data[startIndex + VEHICLE_STATUS_INDEX]));

        // 充电状态 (1字节)
        vehicleData.setChargeStatus(BitOperator.oneByteToInteger(data[startIndex + CHARGE_STATUS_INDEX]));

        // 运行模式 (1字节)
        vehicleData.setRunningMode(BitOperator.oneByteToInteger(data[startIndex + RUNNING_MODE_INDEX]));
        // 车速 (2字节, 0.1km/h)
        int speedInt = BitOperator.parseIntFromBytes(data, startIndex + SPEED_INDEX, 2);
        // 使用字符串构造BigDecimal，并定义0.1的乘数
        BigDecimal speedBD = new BigDecimal(Integer.toString(speedInt)).multiply(new BigDecimal("0.1"));
        vehicleData.setSpeed(speedBD.doubleValue());

        // 累计里程 (4字节, 0.1km)
        int mileageInt = BitOperator.parseIntFromBytes(data, startIndex + TOTAL_MILEAGE_INDEX, 4);
        BigDecimal mileageBD = new BigDecimal(Integer.toString(mileageInt)).multiply(new BigDecimal("0.1"));
        vehicleData.setTotalMileage(mileageBD.doubleValue());

        // 总电压 (2字节, 0.1V)
        // 协议本身是 0.1V, 平台默认单位是mv,所以0.1*1000 = 100
        int voltageInt = BitOperator.parseIntFromBytes(data, startIndex + TOTAL_VOLTAGE_INDEX, 2);
        BigDecimal voltageBD = new BigDecimal(Integer.toString(voltageInt)).multiply(new BigDecimal("100"));
        vehicleData.setTotalVoltage(voltageBD.doubleValue());

        // 总电流 (2字节, 0.1A)
        int currentInt = BitOperator.parseIntFromBytes(data, startIndex + TOTAL_CURRENT_INDEX, 2);
        BigDecimal currentBD = new BigDecimal(Integer.toString(currentInt)).multiply(new BigDecimal("0.1"));
        vehicleData.setTotalCurrent(currentBD.doubleValue());

        // SOC (1字节, 1%)
        vehicleData.setSoc(BitOperator.oneByteToInteger(data[startIndex + SOC_INDEX]));

        // DC-DC状态 (1字节)
        vehicleData.setDcDcStatus(BitOperator.oneByteToInteger(data[startIndex + DC_DC_STATUS_INDEX]));

        // 档位 (1字节)
        vehicleData.setGear(BitOperator.oneByteToInteger(data[startIndex + GEAR_INDEX]));

        // 绝缘电阻 (2字节, 1kΩ)
        vehicleData.setInsulationResistance(
                BitOperator.parseIntFromBytes(data, startIndex + INSULATION_RESISTANCE_INDEX, 2));
        // 设置到消息对象
        msg.setVehicleData(vehicleData);

        ArrayList<Integer> extDataLengths = new ArrayList<>();
        // 根据终端类型进行扩展处理
        if (typeByImei != null && MachineTypeEnum.R12L_GB32.equalByMachineId(typeByImei.getMachineTypeId())) {
            extDataLengths.add(R12L_Gb32_Ext.parseAndSet(data, startIndex, msg));
        }

        // 计算并返回数据长度（支持动态长度）
        return calculateDataLength(extDataLengths);
    }

    /**
     * 解析整车数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 整车数据对象
     */
    public static VehicleData parse(byte[] data, int startIndex) {
        VehicleData vehicleData = new VehicleData();

        // 车辆状态 (1字节)
        vehicleData.setVehicleStatus(BitOperator.oneByteToInteger(data[startIndex + VEHICLE_STATUS_INDEX]));

        // 充电状态 (1字节)
        vehicleData.setChargeStatus(BitOperator.oneByteToInteger(data[startIndex + CHARGE_STATUS_INDEX]));

        // 运行模式 (1字节)
        vehicleData.setRunningMode(BitOperator.oneByteToInteger(data[startIndex + RUNNING_MODE_INDEX]));

        // 车速 (2字节, 0.1km/h)
        vehicleData.setSpeed(BitOperator.parseIntFromBytes(data, startIndex + SPEED_INDEX, 2) * 0.1);

        // 累计里程 (4字节, 0.1km)
        vehicleData.setTotalMileage(BitOperator.parseIntFromBytes(data, startIndex + TOTAL_MILEAGE_INDEX, 4) * 0.1);

        // 总电压 (2字节, 0.1V)
        vehicleData.setTotalVoltage(BitOperator.parseIntFromBytes(data, startIndex + TOTAL_VOLTAGE_INDEX, 2) * 0.1);

        // 总电流 (2字节, 0.1A)
        vehicleData.setTotalCurrent(BitOperator.parseIntFromBytes(data, startIndex + TOTAL_CURRENT_INDEX, 2) * 0.1);

        // SOC (1字节, 1%)
        vehicleData.setSoc(BitOperator.oneByteToInteger(data[startIndex + SOC_INDEX]));

        // DC-DC状态 (1字节)
        vehicleData.setDcDcStatus(BitOperator.oneByteToInteger(data[startIndex + DC_DC_STATUS_INDEX]));

        // 档位 (1字节)
        vehicleData.setGear(BitOperator.oneByteToInteger(data[startIndex + GEAR_INDEX]));

        // 绝缘电阻 (2字节, 1kΩ)
        vehicleData.setInsulationResistance(
                BitOperator.parseIntFromBytes(data, startIndex + INSULATION_RESISTANCE_INDEX, 2));

        return vehicleData;
    }

    /**
     * 计算数据长度（支持动态长度，可接受任意数量的长度值）
     *
     * @param dataLengths 可变参数，表示多个数据长度值
     * @return 计算后的总长度或其他指标
     */
    private static int calculateDataLength(ArrayList<Integer> dataLengths) {
        // 基础长度
        int baseLength = INFO_BODY_LENGTH;

        // 处理可变参数：这里示例为将所有传入的长度相加
        int totalDynamicLength = 0;
        for (Integer length : dataLengths) {
            if (length != null) {
                totalDynamicLength += length;
            }
        }

        // 返回基础长度与动态长度的总和（具体逻辑根据你的需求调整）
        return baseLength + totalDynamicLength;
    }

    public static class R12L_Gb32_Ext {
        public static int parseAndSet(byte[] data, int startIndex, RealTimeInfoMsg msg) {
            // R12L-GB32新增扩展数据长度为4字节,但不做任何解析
            return 4;
        }
    }

}
