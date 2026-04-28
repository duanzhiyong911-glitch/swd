package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 * @author LSY
 * @since 2022/9/14
 */
public class PositionAlarmParser {

    // 告警标识位
    /** 紧急报瞥触动报警开关后触发 **/
    private static final int EMERGENCY_ALARM_INDEX = 0;
    /** 超速报警 **/
    private static final int SPEED_ALARM_INDEX = EMERGENCY_ALARM_INDEX + 1;
    /** 疲劳驾驶 **/
    private static final int ACC_TIMEOUT_ALARM_INDEX = SPEED_ALARM_INDEX + 1;
    /** 预警 **/
    private static final int ALERT_ALARM_INDEX = ACC_TIMEOUT_ALARM_INDEX + 1;
    /** GNSS模块发生故障 **/
    private static final int GNSS_ERROR_ALARM_INDEX = ALERT_ALARM_INDEX + 1;
    /** GNSS天线未接或被剪断 **/
    private static final int GNSS_CUT_ALARM_INDEX = GNSS_ERROR_ALARM_INDEX + 1;
    /** GNSS天线短路 **/
    private static final int GNSS_SHORT_CIRCUIT_ALARM_INDEX = GNSS_CUT_ALARM_INDEX + 1;
    /** 终端主电源欠压 **/
    private static final int POWER_LACK_ALARM_INDEX = GNSS_SHORT_CIRCUIT_ALARM_INDEX + 1;
    /** 终端主电源掉电 **/
    private static final int BATTERY_BREAK_ALARM_INDEX = POWER_LACK_ALARM_INDEX + 1;
    /** 终端LCD或显示器故障 **/
    private static final int DISPLAY_ERROR_ALARM_INDEX = BATTERY_BREAK_ALARM_INDEX + 1;
    /** TTS模块故障 **/
    private static final int TTS_ERROR_ALARM_INDEX = DISPLAY_ERROR_ALARM_INDEX + 1;
    /** 摄像头故障 **/
    private static final int CAMERA_ERROR_ALARM_INDEX = TTS_ERROR_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_1_ALARM_INDEX = CAMERA_ERROR_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_2_ALARM_INDEX = RESERVE_1_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_3_ALARM_INDEX = RESERVE_2_ALARM_INDEX + 1;
    /** 保留 G511/G611震动报警位**/
    private static final int RESERVE_4_ALARM_INDEX = RESERVE_3_ALARM_INDEX + 1;
    /** 震动报警(G510/G610) **/
    private static final int RESERVE_VIBRATION_ALARM_INDEX = RESERVE_4_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_6_ALARM_INDEX = RESERVE_VIBRATION_ALARM_INDEX + 1;
    /** 当天累计驾驶超时 **/
    private static final int DRIVING_TIME_OUT_FOR_THE_DAY_ALARM_INDEX = RESERVE_6_ALARM_INDEX + 1;
    /** 超时停车 **/
    private static final int PARKING_TIMEOUT_ALARM_INDEX = DRIVING_TIME_OUT_FOR_THE_DAY_ALARM_INDEX + 1;
    /** 进出区域 **/
    private static final int TER_GEO_ALARM_INDEX = PARKING_TIMEOUT_ALARM_INDEX + 1;
    /** 进出路线 **/
    private static final int TER_PATH_ALARM_INDEX = TER_GEO_ALARM_INDEX + 1;
    /** 路段行驶时间不足/过长 **/
    private static final int SEGMENT_TRAVEL_TIME_ALARM_INDEX = TER_PATH_ALARM_INDEX + 1;
    /** 路线偏离报警 **/
    private static final int ROUTE_DEVIATED_ALARM_INDEX = SEGMENT_TRAVEL_TIME_ALARM_INDEX + 1;
    /** 车辆VSS故障 **/
    private static final int VSS_ERROR_ALARM_INDEX = ROUTE_DEVIATED_ALARM_INDEX + 1;
    /** 车辆油量异常 **/
    private static final int OIL_CHANGE_ALARM_INDEX = VSS_ERROR_ALARM_INDEX + 1;
    /** 车辆被盗(通过车辆防盗器) **/
    private static final int ANTI_THEFT_ALARM_INDEX = OIL_CHANGE_ALARM_INDEX + 1;
    /** 车辆非法点火 **/
    private static final int ILLEGAL_IGNITION_ALARM_INDEX = ANTI_THEFT_ALARM_INDEX + 1;
    /**
     * 声控报警
     */
    private static final int VOICE_CONTROL_ALARM_INDEX = ILLEGAL_IGNITION_ALARM_INDEX;
    /** 车辆非法位移 **/
    private static final int CAR_MOVED_ALARM_INDEX = ILLEGAL_IGNITION_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_7_ALARM_INDEX = CAR_MOVED_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_8_ALARM_INDEX = RESERVE_7_ALARM_INDEX + 1;
    /** 保留 **/
    private static final int RESERVE_9_ALARM_INDEX = RESERVE_8_ALARM_INDEX + 1;

    static void parseAlarm(byte[] alarmFlag, Position position, Terminal terminal) {
        parseSOS(alarmFlag, position);
        parseOverSpeed(alarmFlag, position);
        parseAccTimeout(alarmFlag, position);
        parsePowerLeak(alarmFlag, position, terminal);
        parseBatteryBreak(alarmFlag, position);
        parseOilChange(alarmFlag, position);
        parseCarMoved(alarmFlag, position);
        parseVibration(alarmFlag,position);
        parseVibrationAlarm(alarmFlag, position);
        parseVoiceControlAlarm(alarmFlag, position);
        parseLightPerceptionAlarm(alarmFlag,position);
    }

    private static void parseLightPerceptionAlarm(byte[] alarmFlag, Position position) {
        int vibrationAlarm = BitOperator.getBitAt(alarmFlag, ANTI_THEFT_ALARM_INDEX);
        if (isValid(vibrationAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_LIGHT);
        }
    }

    private static void parseVoiceControlAlarm(byte[] alarmFlag, Position position) {
        int vibrationAlarm = BitOperator.getBitAt(alarmFlag, VOICE_CONTROL_ALARM_INDEX);
        if (isValid(vibrationAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_VOICE_OPERATED);
        }
    }

    private static void parseVibration(byte[] alarmFlag, Position position) {
        int vibrationAlarm = BitOperator.getBitAt(alarmFlag, RESERVE_VIBRATION_ALARM_INDEX);
        if (isValid(vibrationAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }
    }

    private static void parseSOS(byte[] alarmFlag, Position position) {
        int sosAlarm = BitOperator.getBitAt(alarmFlag, EMERGENCY_ALARM_INDEX);
        if (isValid(sosAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
        }
    }

    private static void parseCarMoved(byte[] alarmFlag, Position position) {
        int carMovedAlarm = BitOperator.getBitAt(alarmFlag, CAR_MOVED_ALARM_INDEX);
        if (isValid(carMovedAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CAR_MOVED);
        }
    }

    private static void parseOilChange(byte[] alarmFlag, Position position) {
        int oilChangeAlarm = BitOperator.getBitAt(alarmFlag, OIL_CHANGE_ALARM_INDEX);
        if (isValid(oilChangeAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OIL_CHANGE);
        }
    }

    private static void parseBatteryBreak(byte[] alarmFlag, Position position) {
        int batteryBreakAlarm = BitOperator.getBitAt(alarmFlag, BATTERY_BREAK_ALARM_INDEX);
        if (isValid(batteryBreakAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
        }
    }

    private static void parsePowerLeak(byte[] alarmFlag, Position position, Terminal terminal) {
        Integer machineTypeId = terminal.getMachineTypeId();
        int powerLeakAlarm = BitOperator.getBitAt(alarmFlag, POWER_LACK_ALARM_INDEX);
        if (isValid(powerLeakAlarm)) {
            if (MachineTypeEnum.CZ02.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CZ01.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iZ02.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iZ01.equalByMachineId(machineTypeId)){
                position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
            }else {
                position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
            }
        }
    }

    private static void parseAccTimeout(byte[] alarmFlag, Position position) {
        int accTimeoutAlarm = BitOperator.getBitAt(alarmFlag, ACC_TIMEOUT_ALARM_INDEX);
        if (isValid(accTimeoutAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT);
        }
    }

    private static void parseOverSpeed(byte[] alarmFlag, Position position) {
        int overSpeedAlarm = BitOperator.getBitAt(alarmFlag, SPEED_ALARM_INDEX);
        if (isValid(overSpeedAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
        }
    }

    private static void parseVibrationAlarm(byte[] alarmFlag, Position position) {
        int vibrationAlarm = BitOperator.getBitAt(alarmFlag, RESERVE_4_ALARM_INDEX);
        if (isValid(vibrationAlarm)) {
            position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }
    }

    /**
     * 告警位是否有效
     * @param bit 告警位
     * @return 是否有效
     */
    private static boolean isValid(int bit) {
        return bit == 1;
    }
}
