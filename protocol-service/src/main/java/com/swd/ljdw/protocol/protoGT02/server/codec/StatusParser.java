package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/17
 */
public class StatusParser {

    private static final int FENCE_OUT_ALARM_INDEX = 1;
    private static final int RESERVE_1_INDEX = FENCE_OUT_ALARM_INDEX + 1;
    private static final int RESERVE_2_INDEX = RESERVE_1_INDEX + 1;
    private static final int FENCE_IN_ALARM_INDEX = RESERVE_2_INDEX + 1;
    private static final int RESERVE_3_INDEX = FENCE_IN_ALARM_INDEX + 1;
    private static final int OVER_SPEEDING_ALARM_INDEX = RESERVE_3_INDEX + 1;
    private static final int RESERVE_4_INDEX = OVER_SPEEDING_ALARM_INDEX + 1;
    private static final int RESERVE_5_INDEX = RESERVE_4_INDEX + 1;
    private static final int RESERVE_6_INDEX = RESERVE_5_INDEX + 1;
    private static final int RESERVE_7_INDEX = RESERVE_6_INDEX + 1;
    private static final int RESERVE_8_INDEX = RESERVE_7_INDEX + 1;
    private static final int LOW_BATTERY_ALARM_INDEX = RESERVE_8_INDEX + 1;
    private static final int VIBRATION_ALARM_INDEX = LOW_BATTERY_ALARM_INDEX + 1;
    private static final int ACC_OFF_INDEX = VIBRATION_ALARM_INDEX + 1;
    private static final int VEHICLE_SECURITY_CONDITION_INDEX = ACC_OFF_INDEX + 1;
    private static final int DOOR_OPEN_INDEX = VEHICLE_SECURITY_CONDITION_INDEX + 1;
    private static final int RESERVE_9_INDEX = DOOR_OPEN_INDEX + 1;
    private static final int RESERVE_10_INDEX = RESERVE_9_INDEX + 1;
    private static final int RESERVE_11_INDEX = RESERVE_10_INDEX + 1;
    private static final int VEHICLE_BATTERY_REMOVE_CONDITION_INDEX = RESERVE_11_INDEX + 1;
    private static final int DEVICE_POWERED_BY_THE_BACKUP_BATTERY_INDEX = VEHICLE_BATTERY_REMOVE_CONDITION_INDEX + 1;
    private static final int SOS_ALARM_INDEX = DEVICE_POWERED_BY_THE_BACKUP_BATTERY_INDEX + 1;
    private static final int RESERVE_12_INDEX = SOS_ALARM_INDEX + 1;
    private static final int GPS_RECEIVER_FAULT_ALARM_INDEX = RESERVE_12_INDEX + 1;
    private static final int RESERVE_13_INDEX = GPS_RECEIVER_FAULT_ALARM_INDEX + 1;
    private static final int RESERVE_14_INDEX = RESERVE_13_INDEX + 1;
    private static final int RESERVE_15_INDEX = RESERVE_14_INDEX + 1;
    private static final int VEHICLE_BATTERY_REMOVE_CONDITION_ALARM_INDEX = RESERVE_15_INDEX + 1;
    private static final int CUT_OFF_OIL_CONDITION_INDEX = VEHICLE_BATTERY_REMOVE_CONDITION_ALARM_INDEX + 1;
    private static final int ANTI_TAMPER_ALARM_INDEX = CUT_OFF_OIL_CONDITION_INDEX + 1;
    private static final int RESERVE_16_INDEX = ANTI_TAMPER_ALARM_INDEX + 1;
    private static final int TEMPERATURE_ALARM_INDEX = RESERVE_16_INDEX + 1;

    public static void parse(String status, Position position) {
        byte[] statusBytes = HexStringUtils.hexString2Bytes(status);
        parseOverSpeedingAlarm(statusBytes, position);
        parseLowBatteryAlarm(statusBytes, position);
        parseVibrationAlarm(statusBytes, position);
        parseAcc(statusBytes, position);
        parseDoorOpen(statusBytes, position);
        parseSOSAlarm(statusBytes, position);
    }

    /**
     * SOS告警解析
     * @param statusBytes 状态
     * @param position 定位信息
     */
    @SuppressWarnings("AlibabaLowerCamelCaseVariableNaming")
    private static void parseSOSAlarm(byte[] statusBytes, Position position) {
        int sosAlarm = BitOperator.getBitAt(statusBytes, SOS_ALARM_INDEX);
        if (isValid(sosAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }
    }

    /**
     * 车门开告警解析
     * @param statusBytes 状态
     * @param position 定位信息
     */
    private static void parseDoorOpen(byte[] statusBytes, Position position) {
        int doorOpen = BitOperator.getBitAt(statusBytes, DOOR_OPEN_INDEX);
        if (isValid(doorOpen)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_DOOR_OPENED);
        }
    }

    /**
     * acc状态解析
     * @param statusBytes 状态
     * @param position 定位信息
     */
    private static void parseAcc(byte[] statusBytes, Position position) {
        int accOffAlarm = BitOperator.getBitAt(statusBytes, ACC_OFF_INDEX);
        if (isValid(accOffAlarm)) {
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(LocationEumDef.Ext_Acc_Off));
        } else {
            position.addStatus(Objects.toString(PositionStatus.STATUS_ACCON));
            position.getExDataMap().put(LocationEumDef.Ext_Acc_Status, Objects.toString(LocationEumDef.Acc_On_Stop));
        }
    }

    /**
     * 震动告警解析
     * @param statusBytes 状态
     * @param position 定位信息
     */
    private static void parseVibrationAlarm(byte[] statusBytes, Position position) {
        int vibrationAlarm = BitOperator.getBitAt(statusBytes, VIBRATION_ALARM_INDEX);
        if (isValid(vibrationAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }
    }

    /**
     * 低电告警解析
     * @param statusBytes 状态
     * @param position 定位信息
     */
    private static void parseLowBatteryAlarm(byte[] statusBytes, Position position) {
        int lowBatteryAlarm = BitOperator.getBitAt(statusBytes, LOW_BATTERY_ALARM_INDEX);
        if (isValid(lowBatteryAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
        }
    }

    /**
     * 超速告警解析
     * @param statusBytes 状态
     * @param position 定位信息
     */
    public static void parseOverSpeedingAlarm(byte[] statusBytes, Position position) {
        int overSpeedAlarm = BitOperator.getBitAt(statusBytes, OVER_SPEEDING_ALARM_INDEX);
        if (isValid(overSpeedAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
        }
    }

    /**
     * 告警位是否有效
     * @param bit 告警位
     * @return 是否有效
     */
    private static boolean isValid(int bit) {
        return bit == 0;
    }
}
