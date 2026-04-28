package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.MotorData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

import java.util.ArrayList;
import java.util.List;

/**
 * 驱动电机数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class MotorDataParser extends MsgDecoderBase {

    /**
     * 驱动电机个数索引
     */
    private static final int MOTOR_COUNT_INDEX = 0;
    /**
     * 驱动电机个数长度
     */
    private static final int MOTOR_COUNT_LENGTH = 1;

    /**
     * 单个电机信息长度
     */
    private static final int SINGLE_MOTOR_INFO_LENGTH = 12;

    /**
     * 解析驱动电机数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        MotorData motorData = parse(data, startIndex, typeByImei);
        msg.setMotorData(motorData);
        return calculateLength(data, startIndex);
    }

    /**
     * 解析驱动电机数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 驱动电机数据对象
     */
    public static MotorData parse(byte[] data, int startIndex, Terminal typeByImei) {
        MotorData motorData = new MotorData();

        // 驱动电机个数 (1字节)
        int motorCount = BitOperator.oneByteToInteger(data[startIndex + MOTOR_COUNT_INDEX]);
        motorData.setMotorCount(motorCount);

        // 解析每个电机信息
        List<MotorData.MotorInfo> motorInfoList = new ArrayList<>();
        int currentIndex = startIndex + MOTOR_COUNT_LENGTH;

        for (int i = 0; i < motorCount; i++) {
            MotorData.MotorInfo motorInfo = parseSingleMotorInfo(data, currentIndex);
            motorInfoList.add(motorInfo);
            currentIndex += SINGLE_MOTOR_INFO_LENGTH;
        }

        motorData.setMotorInfoList(motorInfoList);
        return motorData;
    }

    /**
     * 解析单个电机信息
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 单个电机信息对象
     */
    private static MotorData.MotorInfo parseSingleMotorInfo(byte[] data, int startIndex) {
        MotorData.MotorInfo motorInfo = new MotorData.MotorInfo();

        // 驱动电机序号 (1字节)
        motorInfo.setMotorSequence(data[startIndex] & 0xFF);

        // 驱动电机状态 (1字节)
        motorInfo.setMotorStatus(data[startIndex + 1] & 0xFF);

        // 驱动电机控制器温度 (1字节, 偏移量40℃，单位1℃)
        motorInfo.setControllerTemperature(data[startIndex + 2] & 0xFF);

        // 驱动电机转速 (2字节, 1r/min)
        motorInfo.setMotorSpeed(BitOperator.parseIntFromBytes(data, startIndex + 3, 2));

        // 驱动电机转矩 (2字节, 偏移量2000，单位0.1N·m)
        motorInfo.setMotorTorque((BitOperator.parseIntFromBytes(data, startIndex + 5, 2) - 2000) * 0.1);

        // 驱动电机温度 (1字节, 偏移量40℃，单位1℃)
        motorInfo.setMotorTemperature(data[startIndex + 7] & 0xFF);

        // 电机控制器输入电压 (2字节, 0.1V)
        motorInfo.setControllerInputVoltage(BitOperator.parseIntFromBytes(data, startIndex + 8, 2) * 0.1);

        // 电机控制器直流母线电流 (2字节, 0.1A)
        motorInfo.setControllerDcCurrent(BitOperator.parseIntFromBytes(data, startIndex + 10, 2) * 0.1);

        return motorInfo;
    }

    /**
     * 计算驱动电机数据总长度
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 数据总长度
     */
    public static int calculateLength(byte[] data, int startIndex) {
        int motorCount = data[startIndex + MOTOR_COUNT_INDEX] & 0xFF;
        return MOTOR_COUNT_LENGTH + motorCount * SINGLE_MOTOR_INFO_LENGTH;
    }
}
