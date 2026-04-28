package com.swd.ljdw.commons.constant;

import com.google.common.collect.Lists;

import java.util.*;

/**
 * @author zcone
 */
public class AlarmTypeConstant {
    /** 未知报警，用作默认值 */
    public static final Integer ALARM_TYPE_UN_KNOW = 0;
    /** 震动报警 */
    public static final Integer ALARM_TYPE_SHAKING = 1;
    /** 断电报警 */
    public static final Integer ALARM_TYPE_BATTERY_BREAK = 2;
    /** 低电报警（总览，包含8） */
    public static final Integer ALARM_TYPE_POWER_LACK = 3;
    /** SOS求救 */
    public static final Integer ALARM_TYPE_SOS = 4;
    /** 超速报警 */
    public static final Integer ALARM_TYPE_OVER_SPEED = 5;
    /** 单车围栏出界告警 */
    public static final Integer ALARM_TYPE_GEO_OUT = 6;
    /** 位移报警 */
    public static final Integer ALARM_TYPE_CAR_MOVED = 7;
    /** 外电低电报警 */
    public static final Integer ALARM_TYPE_POWER_LACK_EX = 8;
    /** 出区域报警 */
    public static final Integer ALARM_TYPE_EXIT_GEO_EX = 9;
    /** 拆机报警（总览，包含11,13） */
    public static final Integer ALARM_TYPE_TEAR_DOWN = 10;
    /** 光感报警 */
    public static final Integer ALARM_TYPE_LIGHT = 11;
    /** 磁感报警 */
    public static final Integer ALARM_TYPE_ELE = 12;
    /** 防拆报警 */
    public static final Integer ALARM_TYPE_TEAR = 13;
    /** 蓝牙报警 */
    public static final Integer ALARM_TYPE_BLE = 14;
    /** 信号屏蔽报警 */
    public static final Integer ALARM_TYPE_SIGNAL = 15;
    /** 伪基站报警 */
    public static final Integer ALARM_TYPE_WEI_CELL = 16;
    /** 单车围栏进入告警 */
    public static final Integer ALARM_TYPE_GEO_IN = 17;
    /** 终端围栏进入告警 */
    public static final Integer ALARM_TYPE_MACHINE_IN = 18;
    /** 终端围栏出界告警 */
    public static final Integer ALARM_TYPE_MACHINE_OUT = 19;
    /** 车门打开报警(不再使用，前端屏蔽了) */
    public static final Integer ALARM_TYPE_DOOR_OPENED = 20;
    /** 疲劳驾驶 */
    public static final Integer ALARM_TYPE_ACC_TIMEOUT = 21;
    /** 二押点围栏进入告警 */
    public static final Integer ALARM_TYPE_USERFENCE_IN = 22;
    /** 二押点围栏出界告警 */
    public static final Integer ALARM_TYPE_USERFENCE_OUT = 23;
    /** 二押点停留超时告警 */
    public static final Integer ALARM_TYPE_USERFENCE_STOP = 24;
    /** 离线告警 */
    public static final Integer ALARM_TYPE_OFFLINE = 25;
    /** 风控电子围栏进入告警 */
    public static final Integer ALARM_TYPE_CARRFENCE_IN = 26;
    /** 风控电子围栏出界告警 */
    public static final Integer ALARM_TYPE_CARRFENCE_OUT = 27;
    /** 电子围栏进入告警（总览，包含17,18,22,26） */
    public static final Integer ALARM_TYPE_FENCE_IN = 28;
    /** 电子围栏出界告警（总览，包含6,19,23,27） */
    public static final Integer ALARM_TYPE_FENCE_OUT = 29;
    /** 主油量变化告警 */
    public static final Integer ALARM_TYPE_OIL_CHANGE = 30;
    /** ACC打火报警 */
    public static final Integer ALARM_TYPE_ACC_OPEN = 31;
    /** ACC熄火报警 */
    public static final Integer ALARM_TYPE_ACC_CLOSE = 32;
    /**
     * 碰撞报警
     */
    public static final Integer ALARM_TYPE_CRASH = 33;
    /**
     * 上班迟到
     */
    public static final Integer ALARM_TYPE_PUNCH_IN_ARRIVE_LATE = 34;
    /**
     * 下班早退
     */
    public static final Integer ALARM_TYPE_PUNCH_OUT_LEAVE_EARLY = 35;
    /** 高温报警 */
    public static final Integer ALARM_TYPE_TEMPERATURE_HIGH = 40;
    /** 低温报警 */
    public static final Integer ALARM_TYPE_TEMPERATURE_LOW = 45;
    /** 欠压报警 */
    public static final Integer ALARM_TYPE_UNDERVOLTAGE = 55;
    /**急加速报警*/
    public static final Integer ALARM_TYPE_ACCELERATION = 70;
    /**急减速报警*/
    public static final Integer ALARM_TYPE_SLOW_DOWN = 71;
    /**急转弯报警*/
    public static final Integer ALARM_TYPE_SHARP_TURN = 72;
    /** 路径规划偏离报警 */
    public static final Integer ALARM_TYPE_OUTSIDE_THE_PATH = 73;
    /** 路径规划超速报警 */
    public static final Integer ALARM_TYPE_WITHIN_THE_PATH_AND_OVER_SPEED = 74;
    /** 声控报警 */
    public static final Integer ALARM_TYPE_VOICE_OPERATED = 76;
    /** 终端拔出报警 */
    public static final Integer ALARM_TYPE_TERMINAL_UNPLUGGED = 77;
    /** 终端插入报警 */
    public static final Integer ALARM_TYPE_TERMINAL_INSERT = 78;
    /** 拖车报警 */
    public static final Integer ALARM_TYPE_TRAILER = 79;
    /**
     * 接打电话
     */
    public static final Integer ALARM_TYPE_CTP = 80;
    /**
     * 抽烟报警
     */
    public static final Integer ALARM_TYPE_SA = 81;
    /**
     * 分神驾驶
     */
    public static final Integer ALARM_TYPE_DDA = 82;
    /**
     * 驾驶员异常
     */
    public static final Integer ALARM_TYPE_DAA = 83;
    /**
     * 车道偏离
     */
    public static final Integer ALARM_TYPE_FDA = 85;
    /**
     * 车距过近
     */
    public static final Integer ALARM_TYPE_ACD = 86;
    /**
     * 视频信号丢失报警
     */
    public static final Integer ALARM_TYPE_VIDEO_SIGNAL_LOSS = 87;
    /**
     * 视频画面遮挡报警
     */
    public static final Integer ALARM_TYPE_OCCLUDED_VIDEO_PICTURE = 88;
    /**
     * 存储单元故障报警
     */
    public static final Integer ALARM_TYPE_STORAGE_UNIT_FAILURE = 89;
    /**
     * 疲劳驾驶
     */
    public static final Integer ALARM_TYPE_FD = 90;
    /**
     * 前向碰撞报警
     */
    public static final Integer ALARM_TYPE_FCW = 91;
    /** AC开启报警 */
    public static final Integer ALARM_TYPE_AC_ON = 92;
    /** AC关闭报警 */
    public static final Integer ALARM_TYPE_AC_OFF = 93;
    /** 车门开启报警 */
    public static final Integer ALARM_TYPE_DOOR_OPEN = 94;
    /** 车门关闭报警 */
    public static final Integer ALARM_TYPE_DOOR_CLOSE = 95;
    /**
     * 未系安全带
     */
    public static final Integer ALARM_TYPE_SAFETY_BELT_CLOSE = 96;
    
    /**
     * 怠速报警
     */
    public static final Integer ALARM_TYPE_IDLE_ALARM = 97;
    
    /**
     * 受限驾驶报警
     */
    public static final Integer ALARM_TYPE_DRIVE_LIMITATION = 101;
    
    /**普通围栏-出*/
    public static int ALARM_TYPE_COMMON_FENCE_OUT = 103;
    /**普通围栏-入*/
    public static int ALARM_TYPE_COMMON_FENCE_IN = 104;
    /** 入危险区报警 */
    public static Integer ALARM_TYPE_TYPE_DANGER_IN = 105;
    /** 出安全区报警 */
    public static Integer ALARM_TYPE_SAFE_OUT = 106;
    
    
    /** 后方接近报警 */
    public static final int ALARM_TYPE_REAR_APPROACH_ALARM = 107;
    /** 左侧后方接近报警 */
    public static final int ALARM_TYPE_LEFT_REAR_PROXIMITY_ALARM = 108;
    /** 右侧后方接近报警 */
    public static final int ALARM_TYPE_RIGHT_REAR_PROXIMITY_ALARM = 109;
    /**电量警告*/
    public static final int ALARM_TYPE_BATTERY = 110;
    /**
     * 防干扰报警
     */
    public static final Integer ALARM_TYPE_JAMMER_SIGNAL_ALERT = 111;
    /**
     * 围栏超速报警
     */
    public static final Integer ALARM_TYPE_FENCE_OVER_SPEED_ALARM	 = 114;

    /**
     * 子标签高温报警
     */
    public static final Integer LABEL_TEMPERATURE_HIGH = 116;
    /**
     * 子标签低温报警
     */
    public static final Integer LABEL_TEMPERATURE_LOW = 117;
    /** 低油报警 */
    public static final int INSUFFICIENT_FUEL_ALERT = 121;
    /**
     * 副油箱变化报警
     */
    public static final Integer ALARM_TYPE_AUXILIARY_OIL_CHANGE = 125;

    /**
     * 超载报警
     */
    public static final Integer ALARM_TYPE_OVER_LOAD = 127;

    /**
     * 空载报警
     */
    public static final Integer ALARM_TYPE_NO_LOAD = 128;

    /**
     * 停车超时报警类型
     */
    public static final Integer ALARM_TYPE_PARKING_OVERTIME = 132;

    /**
     * 非法开门报警
     */
    public static final Integer ILLEGAL_DOOR_OPEN_ALARM = 137;

    /**
     * 开门超时报警
     */
    public static final Integer DOOR_OPEN_TIMEOUT_ALARM = 138;

    public static Map<String, String> ALARM_TYPE_TRANS_MAP;

    public static Map<Integer,Boolean> fenceInMap=new HashMap<Integer,Boolean>();

    public static Map<Integer,Boolean> fenceOutMap=new HashMap<Integer,Boolean>();

    public static Set<Integer> alarmThePath = new HashSet<>();

    public static Set<Integer> fatigueDrivingAlarmSet = new HashSet<>();

    public static Set<Integer> VIOLATIONS_ALARM_SET = new HashSet<>();

    public static final List<Integer> DOOR_CONTACT_ALARM_LIST = Lists.newArrayList(ILLEGAL_DOOR_OPEN_ALARM, DOOR_OPEN_TIMEOUT_ALARM);
    
    public static final List<Integer> DRIVING_ALARM_TYPES = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
    
    /**
     * BSD报警
     */
    public static final List<Integer> BSD_ALARM_LIST = Arrays.asList(ALARM_TYPE_REAR_APPROACH_ALARM, ALARM_TYPE_LEFT_REAR_PROXIMITY_ALARM, ALARM_TYPE_RIGHT_REAR_PROXIMITY_ALARM);
    /**
     * DSM报警
     */
    public static final List<Integer> DSM_ALARM_LIST = Arrays.asList(ALARM_TYPE_FD, ALARM_TYPE_CTP, ALARM_TYPE_SA, ALARM_TYPE_DDA, ALARM_TYPE_DAA, ALARM_TYPE_SAFETY_BELT_CLOSE);
    /**
     * ADAS报警
     */
    public static final List<Integer> ADAS_ALARM_LIST = Arrays.asList(ALARM_TYPE_FCW, ALARM_TYPE_FDA, ALARM_TYPE_ACD, ALARM_TYPE_SHAKING, ALARM_TYPE_CRASH);
    /**
     * 视频报警
     */
    public static final List<Integer> VIDEO_ALARM_LIST = Arrays.asList(ALARM_TYPE_VIDEO_SIGNAL_LOSS, ALARM_TYPE_OCCLUDED_VIDEO_PICTURE, ALARM_TYPE_STORAGE_UNIT_FAILURE);
    /**
     * 带附件的报警类型
     */
    public static final List<Integer> ATTACH_ALARM_LIST = Arrays.asList(ALARM_TYPE_CTP, ALARM_TYPE_SA, ALARM_TYPE_DDA, ALARM_TYPE_DAA, ALARM_TYPE_FD, ALARM_TYPE_FDA, ALARM_TYPE_ACD, ALARM_TYPE_FCW, ALARM_TYPE_REAR_APPROACH_ALARM, ALARM_TYPE_LEFT_REAR_PROXIMITY_ALARM, ALARM_TYPE_RIGHT_REAR_PROXIMITY_ALARM, ALARM_TYPE_SAFETY_BELT_CLOSE);

    /**
     * 无需校验报警时间间隔的类型
     */
    public static final List<Integer> NO_CHECK_TIME_ALARM_LIST = Arrays.asList(ALARM_TYPE_OUTSIDE_THE_PATH, ALARM_TYPE_IDLE_ALARM,
            LABEL_TEMPERATURE_HIGH, LABEL_TEMPERATURE_LOW, INSUFFICIENT_FUEL_ALERT,
            ALARM_TYPE_OIL_CHANGE, ALARM_TYPE_AUXILIARY_OIL_CHANGE,ALARM_TYPE_OVER_LOAD,ALARM_TYPE_NO_LOAD,
            ILLEGAL_DOOR_OPEN_ALARM, DOOR_OPEN_TIMEOUT_ALARM);
    
    
    static{
        fenceInMap.put(ALARM_TYPE_GEO_IN, true);//17
        fenceOutMap.put(ALARM_TYPE_GEO_OUT, true);//6

        fenceInMap.put(ALARM_TYPE_USERFENCE_IN, true);//22
        fenceOutMap.put(ALARM_TYPE_USERFENCE_OUT, true);//23

        fenceInMap.put(ALARM_TYPE_CARRFENCE_IN, true);//26
        fenceOutMap.put(ALARM_TYPE_CARRFENCE_OUT, true);//27

        alarmThePath.add(ALARM_TYPE_OUTSIDE_THE_PATH);//73
        alarmThePath.add(ALARM_TYPE_WITHIN_THE_PATH_AND_OVER_SPEED);//74

        fatigueDrivingAlarmSet.add(ALARM_TYPE_ACC_TIMEOUT);//21
        fatigueDrivingAlarmSet.add(ALARM_TYPE_FD);//90

        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_OVER_SPEED);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_ACCELERATION);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_SLOW_DOWN);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_SHARP_TURN);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_IDLE_ALARM);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_SAFETY_BELT_CLOSE);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_CTP);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_SA);
        VIOLATIONS_ALARM_SET.add(ALARM_TYPE_DDA);
        VIOLATIONS_ALARM_SET.addAll(Arrays.asList(ALARM_TYPE_FD));
    }

    public static String getMergeAlarmType(Integer alarmType) {
        String name = "";
        for (MergeAlarmType mergeAlarmType : MergeAlarmType.values()) {
            if (Objects.equals(mergeAlarmType.getType(), alarmType)) {
                name = mergeAlarmType.getName();
            }
        }
        return name;
    }

    public static void init(Map<String, String> alarmTypeTransMap) {
        ALARM_TYPE_TRANS_MAP = alarmTypeTransMap;
    }

    public static String getAlarmTrans(String alarmTypeIdStr) {
        return ALARM_TYPE_TRANS_MAP.getOrDefault(alarmTypeIdStr, alarmTypeIdStr);
    }

    public enum MergeAlarmType {
        /**
         * 合并报警类型
         */
        ALARM_TYPE_POWER_LACK(3, "低电报警"),
        ALARM_TYPE_POWER_LACK_EX(8, "外电低电报警"),
        ;

        private Integer type;

        private String name;

        MergeAlarmType(Integer type, String name) {
            this.type = type;
            this.name = name;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

}
