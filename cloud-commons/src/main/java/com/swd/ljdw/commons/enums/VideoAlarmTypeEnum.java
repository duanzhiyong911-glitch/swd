package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author LJY
 */
@Getter
@AllArgsConstructor
public enum VideoAlarmTypeEnum {
    /**
     * 报警类型枚举
     */
    UNKNOWN("UNKNOWN", "未知报警", "Unknown Alert", AlarmTypeTranslate.UNKNOWN_ALARM),
    MAKE_AND_RECEIVE_PHONE("DSM", "接打电话报警", "Phone Calling Alert", AlarmTypeTranslate.CALL_THE_POLICE),
    SMOKING_ALARM("DSM", "抽烟报警", "Smoking alert", AlarmTypeTranslate.SMOKING_ALARM),
    DISTRACTED_DRIVING("DSM", "分神驾驶报警", "Distracted driving", AlarmTypeTranslate.DISTRACTED_DRIVING_ALARM),
    DRIVER_ABNORMALITY("DSM", "驾驶员异常报警", "Driver abnormal", AlarmTypeTranslate.DRIVER_ABNORMAL_ALARM),
    LANE_DEPARTURE("ADAS", "车道偏离报警", "Lane Departure Alert", AlarmTypeTranslate.LANE_DRIFT_ALARM),
    CAR_TOO_CLOSE("ADAS", "车距过近报警", "Distance Monitoring Alert", AlarmTypeTranslate.VEHICLE_CLOSE_CALL),
    ALARM_FD("DSM", "疲劳驾驶", "Fatigue Driving Alert", AlarmTypeTranslate.TIRED_DRIVING),
    ALARM_FCW("ADAS", "前向碰撞报警", "Forward Collision Alert", AlarmTypeTranslate.FORWARD_COLLISION_ALARM),
    SAFETY_BELT_CLOSE("DSM", "未系安全带报警", "Seat belt alarm", AlarmTypeTranslate.NOT_WEARING_A_SEAT_BELT),
    REAR_APPROACH_ALARM("BSD", "后方接近报警", "Rear Approach Alert", AlarmTypeTranslate.REAR_APPROACH_WARNING),
    LEFT_REAR_PROXIMITY_ALARM("BSD", "左侧后方接近报警", "The rear on the left is close to the alarm", AlarmTypeTranslate.LEFT_REAR_APPROACH_ALARM),
    RIGHT_REAR_PROXIMITY_ALARM("BSD", "右侧后方接近报警", "The right side is close to the alarm", AlarmTypeTranslate.RIGHT_REAR_APPROACH_ALARM),

    RAPID_ACCELERATION_ALARM("ADE", "急加速报警", "Rapid acceleration alarm", AlarmTypeTranslate.RAPID_ACCELERATION_ALARM),
    RAPID_DECELERATION_ALARM("ADE", "急减速报警", "Rapid deceleration alarm", AlarmTypeTranslate.RAPID_DECELERATION_ALARM),
    SHARP_TURN_ALARM("ADE", "急转弯报警", "Sharp turn alarm", AlarmTypeTranslate.SHARP_TURN_ALARM);


    private final String type;
    private final String alarmName;
    private final String alarmEn;
    private final AlarmTypeTranslate alarmTypeTranslate;

    /**
     * ADAS报警
     */
    private static final Set<VideoAlarmTypeEnum> ADAS_ALARM_SET = Collections.unmodifiableSet(
            Stream.of(ALARM_FCW, LANE_DEPARTURE, CAR_TOO_CLOSE).collect(Collectors.toSet())
    );

    /**
     * BSD报警
     */
    private static final Set<VideoAlarmTypeEnum> BSD_ALARM_SET = Collections.unmodifiableSet(
            Stream.of(REAR_APPROACH_ALARM, LEFT_REAR_PROXIMITY_ALARM, RIGHT_REAR_PROXIMITY_ALARM).collect(Collectors.toSet())
    );

    /**
     * DSM报警
     */
    private static final Set<VideoAlarmTypeEnum> DSM_ALARM_SET = Collections.unmodifiableSet(
            Stream.of(ALARM_FD, MAKE_AND_RECEIVE_PHONE, SMOKING_ALARM, DISTRACTED_DRIVING, DRIVER_ABNORMALITY, SAFETY_BELT_CLOSE)
                    .collect(Collectors.toSet())
    );

    public static Integer getTransCodeByAlarmType(Integer alarmType) {
        return getVideoAlarmTypeEnums().stream()
                .filter(v -> Objects.equals(v.getAlarmTypeTranslate().getType(), alarmType))
                .findFirst()
                .orElse(VideoAlarmTypeEnum.UNKNOWN)
                .getAlarmTypeTranslate()
                .getTransCode();
    }

    public static List<Integer> getVideoAlarmTransCodes() {
        return getVideoAlarmTypeEnums().stream()
                .map(v -> v.getAlarmTypeTranslate().getTransCode())
                .collect(Collectors.toList());
    }

    public static List<VideoAlarmTypeEnum> getVideoAlarmTypeEnums() {
        return Arrays.stream(VideoAlarmTypeEnum.values())
                .filter(v -> !Objects.equals(v, VideoAlarmTypeEnum.UNKNOWN))
                .collect(Collectors.toList());
    }

    public static List<Integer> getVideoAlarmTypes() {
        return Arrays.stream(VideoAlarmTypeEnum.values())
                .filter(v -> !Objects.equals(v, VideoAlarmTypeEnum.UNKNOWN))
                .map(v -> v.getAlarmTypeTranslate().getType())
                .collect(Collectors.toList());
    }

    public static VideoAlarmTypeEnum convert(Integer value) {
        return Stream.of(values())
                .filter(bean -> bean.getAlarmTypeTranslate().getType().equals(value))
                .findAny()
                .orElse(UNKNOWN);
    }

    /**
     * 判断是否是 ADAS 报警
     */
    public boolean isAdasAlarm() {
        return ADAS_ALARM_SET.contains(this);
    }

    /**
     * 判断是否是 BSD 报警
     */
    public boolean isBsdAlarm() {
        return BSD_ALARM_SET.contains(this);
    }

    /**
     * 判断是否是 DSM 报警
     */
    public boolean isDsmAlarm() {
        return DSM_ALARM_SET.contains(this);
    }

}
