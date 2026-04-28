package com.swd.ljdw.protocol.protoGB32960.server.codec.parser;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoGB32960.entity.AlarmData;
import com.swd.ljdw.protocol.protoGB32960.entity.RealTimeInfoMsg;
import com.swd.ljdw.protocol.util.BitOperator;

import java.nio.charset.StandardCharsets;

/**
 * 报警数据解析器
 *
 * @author ch
 * @since 2025/9/10
 */
public class AlarmDataParser extends MsgDecoderBase {

    /**
     * 解析报警数据并设置到消息对象中
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @param typeByImei 终端类型
     * @param msg        消息对象
     * @return 数据长度
     */
    public static int parseAndSet(byte[] data, int startIndex, Terminal typeByImei, RealTimeInfoMsg msg) {
        AlarmData alarmData = parse(data, startIndex, typeByImei);
        msg.setAlarmData(alarmData);
        return calculateLength(data, startIndex);
    }

    /**
     * 解析报警数据
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 报警数据对象
     */
    public static AlarmData parse(byte[] data, int startIndex, Terminal typeByImei) {
        AlarmData alarmData = new AlarmData();
        int index = startIndex;

        // 最高报警等级 (1字节)
        alarmData.setMaxAlarmLevel(data[index] & 0xFF);
        index += 1;

        // 通用报警标志 (4字节)
        alarmData.setGeneralAlarmFlag(BitOperator.parseIntFromBytes(data, index, 4));
        index += 4;

        // 可充电储能装置故障
        int energyStorageFaultCount = data[index] & 0xFF;
        alarmData.setEnergyStorageFaultCount(energyStorageFaultCount);
        index += 1;

        if (energyStorageFaultCount > 0) {
            String faultCodes = new String(BitOperator.getByteRange(data, index, energyStorageFaultCount * 4),
                    StandardCharsets.UTF_8);
            alarmData.setEnergyStorageFaultCodes(faultCodes);
            index += energyStorageFaultCount * 4;
        }

        // 驱动电机故障
        int motorFaultCount = data[index] & 0xFF;
        alarmData.setMotorFaultCount(motorFaultCount);
        index += 1;

        if (motorFaultCount > 0) {
            String faultCodes = new String(BitOperator.getByteRange(data, index, motorFaultCount * 4),
                    StandardCharsets.UTF_8);
            alarmData.setMotorFaultCodes(faultCodes);
            index += motorFaultCount * 4;
        }

        // 发动机故障
        int engineFaultCount = data[index] & 0xFF;
        alarmData.setEngineFaultCount(engineFaultCount);
        index += 1;

        if (engineFaultCount > 0) {
            String faultCodes = new String(BitOperator.getByteRange(data, index, engineFaultCount * 4),
                    StandardCharsets.UTF_8);
            alarmData.setEngineFaultCodes(faultCodes);
            index += engineFaultCount * 4;
        }

        // 其他故障
        int otherFaultCount = data[index] & 0xFF;
        alarmData.setOtherFaultCount(otherFaultCount);
        index += 1;

        if (otherFaultCount > 0) {
            String faultCodes = new String(BitOperator.getByteRange(data, index, otherFaultCount * 4),
                    StandardCharsets.UTF_8);
            alarmData.setOtherFaultCodes(faultCodes);
        }

        return alarmData;
    }

    /**
     * 计算报警数据长度
     *
     * @param data       数据字节数组
     * @param startIndex 开始索引
     * @return 数据总长度
     */
    public static int calculateLength(byte[] data, int startIndex) {
        int index = startIndex + 5; // 最高报警等级(1) + 通用报警标志(4)

        // 可充电储能装置故障
        int energyStorageFaultCount = data[index] & 0xFF;
        index += 1 + energyStorageFaultCount * 4;

        // 驱动电机故障
        int motorFaultCount = data[index] & 0xFF;
        index += 1 + motorFaultCount * 4;

        // 发动机故障
        int engineFaultCount = data[index] & 0xFF;
        index += 1 + engineFaultCount * 4;

        // 其他故障
        int otherFaultCount = data[index] & 0xFF;
        index += 1 + otherFaultCount * 4;

        return index - startIndex;
    }
}
