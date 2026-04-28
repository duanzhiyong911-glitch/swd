package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.pojo.AttachInfo;
import com.swd.ljdw.protocol.pojo.Position;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * @author LSY
 * @since 2022/9/14
 */
public class PositionAlarmAndDescriptionDataAttachParser {
    /** 点火上报 **/
    private static final int ACC_ON_ID = 0x0001;
    /** 熄火上报 **/
    private static final int ACC_OFF_ID = 0x0002;
    /** 设防上报 **/
    private static final int ARMED_ID = 0x0003;
    /** 撤防上报 **/
    private static final int DISARM_ID = 0x0004;
    /** 车门打开 **/
    private static final int DOOR_OPENED_ID = 0x0005;
    /** 车门关闭 **/
    private static final int DOOR_CLOSED_ID = 0x0006;
    /** 系统启动 **/
    private static final int SYSTEM_BOOT_ID = 0x0007;
    /** 拖车报警 **/
    private static final int TRAILER_ALARM_ID = 0x0101;
    /** 定位过长报警 **/
    private static final int TARGETING_TOO_LONG__ID = 0x0102;
    /** 终端拔出报警 **/
    private static final int TERMINAL_UNPLUGGED_ID = 0x0103;
    /** 终端插入报警 **/
    private static final int TERMINAL_INSERT_ID = 0x0104;
    /** 低电压报警 **/
    private static final int LOW_VOLTAGE_ALARM_ID = 0x0105;
    /** 怠速过长报警 **/
    private static final int IDLE_TOO_LONG_ID = 0x0106;
    /** 超速报警 **/
    private static final int OVER_SPEED_ALARM_ID = 0x0107;
    /** 疲劳驾驶报警 **/
    private static final int FATIGUE_DRIVING_ID = 0x0108;
    /** 水温报警 **/
    private static final int WATER_TEMPERATURE_ALARM_ID = 0x0109;
    /** 高速空档滑行报警 **/
    private static final int HIGH_SPEED_NEUTRAL_COASTING_ID = 0x010A;
    /** 油耗不支持报警 **/
    private static final int FUEL_CONSUMPTION_NOT_SUPPORT__ID = 0x010B;
    /** OBD不支持报警 **/
    private static final int OBD_NOT_SUPPORT__ID = 0x010C;
    /** 低水温高转速 **/
    private static final int LOW_WATER_TEMPERATURE_AND_HIGH_SPEED_ID = 0x010D;
    /** 总线不睡眠报警 **/
    private static final int BUS_NOT_SLEEPING_ID = 0x010E;
    /** 非法开门 **/
    private static final int ILLEGAL_DOOR_OPEN_ID = 0x010F;
    /** 非法点火 **/
    private static final int ILLEGAL_IGNITION_ID = 0x0110;
    /** 急加速报警 **/
    private static final int RAPID_ACCELERATION_ALARM_ID = 0x0111;
    /** 急减速报警 **/
    private static final int RAPID_DECELERATION_ALARM_ID = 0x0112;
    /** 急拐弯报警 **/
    private static final int SHARP_TURN_ALERT_ID = 0x0113;
    /** 碰撞报警 **/
    private static final int COLLISION_ALERT_ID = 0x0114;
    /** 异常振动报警 **/
    private static final int ABNORMAL_VIBRATION_ALARM_ID = 0x0115;
    /** GPS模块故障报警 **/
    private static final int GPS_ERROR_ID = 0x0201;
    /** FLASH故障报警 **/
    private static final int FLASH_ERROR_ID = 0x0202;
    /** CAN模块故障报警 **/
    private static final int CAN_ERROR_ID = 0x0203;
    /** 3D传感器故障报警 **/
    private static final int MODULE3D_ERROR_ID = 0x0204;
    /** RTC模块故障报警 **/
    private static final int RTC_ERROR_ID = 0x0205;
    /** 温度传感器故障报警 **/
    private static final int TEMPERATURE_SENSOR_FAULT_ID = 0x0206;
    /** 设防玻璃未关提醒 **/
    private static final int FORTIFIED_GLASS_NOT_CLOSED_ID = 0x0301;
    /** 锁车未成功提醒 **/
    private static final int UNSUCCESSFUL_CAR_LOCK_ID = 0x0302;
    /** 超时未设防提醒 **/
    private static final int TIMEOUT_WITHOUT_ARMED_ID = 0x0303;
    /** 急刹车 **/
    private static final int EMERGENCY_BRAKE_ID = 0x0401;
    /** 紧急刹车 **/
    private static final int MOST_EMERGENCY_BRAKE_ID = 0x0402;
    /** 超转速 **/
    private static final int RPM_ID = 0x0403;
    /** PTO怠速 **/
    private static final int PTO_ID = 0x0404;
    /** 低电 **/
    private static final int POWER_LACK_ID = 0x040A;

    private static final Map<Integer, BiFunction<AttachInfo, Position, Position>> ATTACH_FUNCTION = new HashMap<>();
    private static final BiFunction<AttachInfo, Position, Position> DEFAULT_FUNCTION = (attachInfo, position) -> position;

    static {
        ATTACH_FUNCTION.put(DOOR_OPENED_ID, PositionAlarmAndDescriptionDataAttachParser::parseDoorOpened);
        ATTACH_FUNCTION.put(TRAILER_ALARM_ID, PositionAlarmAndDescriptionDataAttachParser::parseTrailerAlarm);
        ATTACH_FUNCTION.put(TERMINAL_UNPLUGGED_ID, PositionAlarmAndDescriptionDataAttachParser::parseTerminalUnplugged);
        ATTACH_FUNCTION.put(TERMINAL_INSERT_ID, PositionAlarmAndDescriptionDataAttachParser::parseTerminalInsert);
        ATTACH_FUNCTION.put(LOW_VOLTAGE_ALARM_ID, PositionAlarmAndDescriptionDataAttachParser::parseLowVoltageAlarm);
        ATTACH_FUNCTION.put(OVER_SPEED_ALARM_ID, PositionAlarmAndDescriptionDataAttachParser::parseOverSpeed);
        ATTACH_FUNCTION.put(RAPID_ACCELERATION_ALARM_ID, PositionAlarmAndDescriptionDataAttachParser::parseAcceleration);
        ATTACH_FUNCTION.put(RAPID_DECELERATION_ALARM_ID, PositionAlarmAndDescriptionDataAttachParser::parseSlowDown);
        ATTACH_FUNCTION.put(SHARP_TURN_ALERT_ID, PositionAlarmAndDescriptionDataAttachParser::parseSharpTurn);
        ATTACH_FUNCTION.put(COLLISION_ALERT_ID, PositionAlarmAndDescriptionDataAttachParser::parseCrash);
        ATTACH_FUNCTION.put(ABNORMAL_VIBRATION_ALARM_ID, PositionAlarmAndDescriptionDataAttachParser::parseShaking);
        ATTACH_FUNCTION.put(POWER_LACK_ID, PositionAlarmAndDescriptionDataAttachParser::parsePowerLack);
    }

    public static BiFunction<AttachInfo, Position, Position> getFunction(Integer attachId) {
        return ATTACH_FUNCTION.getOrDefault(attachId, DEFAULT_FUNCTION);
    }

    private static Position parseDoorOpened(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_DOOR_OPENED);
        return position;
    }

    private static Position parseTrailerAlarm(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TRAILER);
        return position;
    }

    private static Position parseTerminalUnplugged(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TERMINAL_UNPLUGGED);
        return position;
    }

    private static Position parseTerminalInsert(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TERMINAL_INSERT);
        return position;
    }

    private static Position parseLowVoltageAlarm(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
        return position;
    }

    private static Position parseOverSpeed(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OVER_SPEED);
        return position;
    }
    private static Position parseAcceleration(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_ACCELERATION);
        return position;
    }
    private static Position parseSlowDown(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN);
        return position;
    }
    private static Position parseSharpTurn(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        return position;
    }
    private static Position parseCrash(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_CRASH);
        return position;
    }
    private static Position parseShaking(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        return position;
    }

    private static Position parsePowerLack(AttachInfo attachInfo, Position position) {
        position.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
        return position;
    }
}
