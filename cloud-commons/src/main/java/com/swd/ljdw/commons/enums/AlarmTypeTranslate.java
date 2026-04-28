package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Objects;

/**
 * 报警类型枚举
 * @author zzc
 * 2021年9月8日 下午13:46:00
 */
@Getter
public enum AlarmTypeTranslate {
    /** 未知告警 */
    UNKNOWN_ALARM(0,174),
    /** 震动报警 */
    VIBRATION_ALARM(1,146),
    /** 断电报警 */
    POWER_DISCONNECT_ALARM(2,123),
    /** 低电报警 */
    LOW_BATTERY_ALARM(3,149),
    /** SOS求救 */
    SOS_ALARM(4,148),
    /** 超速报警 */
    OVERSPEED_ALARM(5,122),
    /** 出围栏报警 */
    GEO_FENCE_OUT_ALARM(6,124),
    /** 位移报警 */
    DISPLACEMENT_ALARM(7,153),
    /** 外电低电报警 */
    EXTERNAL_LOW_BATTERY_ALARM(8,125),
    /** 出区域报警 */
    OUT_OF_AREA_ALARM(9,126),
    /** 拆机报警 */
    DISASSEMBLE_ALARM(10,147),
    /** 光感报警 */
    LIGHT_SENSING_ALARM(11,127),
    /** 磁感报警 */
    MAGNETIC_SENSING_ALARM(12,128),
    /** 防拆报警 */
    DISMANTAL_ALARM(13,129),
    /** 蓝牙报警 */
    BLUETOOTH_ALARM(14,130),
    /** 信号屏蔽报警 */
    SIGNAL_SHIELDING_ALARM(15,131),
    /** 伪基站报警 */
    FALSE_BASE_STATION_ALARM(16,132),
    /** 入围栏报警 */
    GEO_FENCE_IN_ALARM(17,133),
    /** 入围栏报警 */
    GEO_FENCE_IN_ALARM2(18,133),
    /** 出围栏报警 */
    GEO_FENCE_OUT_ALARM2(19,124),
    /** 车门打开报警 */
    DOOR_OPEN_ALARM(20,134),
    /** 疲劳驾驶 */
    FATIGUE_DRIVING(21,135),
    /** 入二押点告警 */
    ENTRY_MORTGAGE_POINT(22,136),
    /** 出二押点告警 */
    EXIT_MORTGAGE_POINT(23,137),
    /** 停留超时告警 */
    MORTGAGE_POINT_STAY(24,138),
    /** 离线告警 */
    TERMINAL_OFFLINE(25,139),
    /** 入围栏告警 */
    GEO_FENCE_IN_ALARM3(26,133),
    /** 出围栏告警 */
    GEO_FENCE_OUT_ALARM3(27,124),
    /** 入电子围栏告警 */
    GEO_FENCE_IN_ALARMNEW(28,133),
    /** 出电子围栏告警 */
    GEO_FENCE_OUT_ALARMNEW(29,124),
    /** 主油箱偷油告警 */
    OIL_CAPACITY_ALARM(30,159),
    /** ACC开报警 */
    ACC_ON_ALARM(31,144),
    /** ACC关报警 */
    ACC_OFF_ALARM(32,143),
    /** 碰撞报警 */
    COLLISION_ALARM(33,140),
    /** 上班迟到报警 */
    LATE_FOR_WORK_ALARM(34,141),
    /** 下班早退报警 */
    LEAVE_WORK_EARLY_ALARM(35,175),
    /** 倾斜报警 */
    TILT_ALARM(37,141),
    /** 高温报警 */
    HOCHTEMPERATUR_ALARM(40,142),
    /** 低温报警 */
    NIEDRIGTEMPERATUR_ALARM(45,145),
    /** 过压报警 */
    OVERVOLTAGE_ALARM(50,112),
    /** 欠压报警 */
    UNDERVOLTAGE_ALARM(55,154),
    /** 停车报警 */
    PARKING_ALARM(60,119),
    /** 急加速报警 */
    RAPID_ACCELERATION_ALARM(70,150),
    /** 急减速报警 */
    RAPID_DECELERATION_ALARM(71,151),
    /** 急转弯报警 */
    SHARP_TURN_ALARM(72,152),
    /** 路径规划偏离报警 */
    PATH_PLANNING_DEVIATION_ALARM(73,176),
    /** 路径规划超速报警 */
    PATH_PLANNING_OVERSPEED_ALARM(74,177),
    /** 停车超时报警 */
    PARKING_TIMEOUT_ALARM(75, 187),
    /** 声控报警 */
    VOICE_ACTIVATED_ALARM(76, 188),
    /** 终端拔出报警 */
    TERMINAL_PULL_OUT_ALARM(77, 189),
    /** 终端插入报警 */
    TERMINAL_INSERTION_ALARM(78, 190),
    /** 接打电话报警 */
    CALL_THE_POLICE(80, 191),
    /** 抽烟报警 */
    SMOKING_ALARM(81, 192),
    /** 分神驾驶报警 */
    DISTRACTED_DRIVING_ALARM(82, 193),
    /** 驾驶员异常报警 */
    DRIVER_ABNORMAL_ALARM(83, 194),
    /** 车道偏移报警 */
    LANE_DRIFT_ALARM(85, 195),
    /** 车距过近报警 */
    VEHICLE_CLOSE_CALL(86, 196),
    /** 视频信号丢失 */
    VIDEO_SIGNAL_LOSS(87, 197),
    /** 视频画面遮挡 */
    VIDEO_SCREEN_OCCLUSION(88, 198),
    /** 存储单元故障 */
    STORAGE_UNIT_FAILURE(89, 199),
    /** 疲劳驾驶 */
    TIRED_DRIVING(90, 204),
    /** 前向碰撞报警 */
    FORWARD_COLLISION_ALARM(91, 205),
    /** AC开启报警 */
    AC_ON_ALARM(92, 206),
    /** AC关闭报警 */
    AC_OFF_ALARM(93, 207),
    /** 车门开启报警 */
    DOOR_OPENING_ALARM(94, 208),
    /** 车门关闭报警 */
    DOOR_CLOSING_ALARM(95, 209),
    /** 未系安全带 */
    NOT_WEARING_A_SEAT_BELT(96, 359),
    /** 怠速报警 */
    IDLE_ALARM(97, 351),
    /** 蓝牙断开报警 */
    BLUETOOTH_DISCONNECT_ALARM(98, 360),
    /** 紧急求助报警 */
    EMERGENCY_HELP_ALARM(99, 361),
    /** 经过普通围栏报警 */
    ALARM_VIA_ORDINARY_FENCE(100, 362),
    /** 受限驾驶报警 */
    RESTRICTED_DRIVING_ALARM(101, 352),
    /** 后方接近报警 */
    REAR_APPROACH_WARNING(107, 353),
    /** 左侧后方接近报警 */
    LEFT_REAR_APPROACH_ALARM(108, 354),
    /** 右侧后方接近报警 */
    RIGHT_REAR_APPROACH_ALARM(109, 355),
    /** 防干扰报警 */
    JAMMER_SIGNAL_ALERT(111,356),
    /** 围栏超速报警 */
    FENCE_OVERSPEED_ALARM(114, 357),
    /** 区域超速报警 */
    ZONE_OVERSPEED_ALARM(115, 363),
    /** 子标签高温报警 */
    SUB_LABEL_HIGH_TEMPERATURE_ALARM(116, 364),
    /** 子标签低温报警 */
    SUB_LABEL_LOW_TEMPERATURE_ALARM(117, 365),
    /** 侧翻报警 */
    ROLLOVER_ALARM(118, 358),
    // 轻微碰撞报警 中等碰撞报警  严重碰撞报警
    ALARM_122(122, 61073),
    ALARM_123(123, 61074),
    ALARM_124(124, 61075),
    /** 低油报警 */
    LOW_OIL_ALARM(121,383),
    /** 副油箱偷油告警 */
    AUX_TANK_FUEL_ALERT(125, 402),
    /** 超载报警 */
    OVERLOAD_ALARM(127, 438),
    /** 空载报警 */
    UNDERLOAD_ALARM(128, 439),
    /** 停车超时报警 */
    PARKING_TIMEOUT_PLATFORM_ALARM(132, 4999),
    /** 跌落报警 */
    DROP_ALARM(134, 4975),
    /** 落水报警 */
    FALL_WATER_ALARM(136, 4988),
    /**
     * 非法开门报警
     */
    ILLEGAL_DOOR_OPEN_ALARM(137, 1388),
    /**
     * 开门超时报警
     */
    DOOR_OPEN_TIMEOUT_ALARM(138, 1389),
    ;


    private final Integer type;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.ALARM;
    // TODO 翻译编码
    private final Integer transCode;

    AlarmTypeTranslate(Integer type, Integer transCode) {
        this.type = type;
        this.transCode = transCode;
    }

    public static Integer getTransCodeByType(Integer type) {
        for (AlarmTypeTranslate alarmTypeTranslate : AlarmTypeTranslate.values()) {
            if (Objects.equals(alarmTypeTranslate.getType(), type)) {
                return alarmTypeTranslate.getTransCode();
            }
        }
        return UNKNOWN_ALARM.getTransCode();
    }
}
