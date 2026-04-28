package com.swd.ljdw.protocol.constant;

public class AlarmTypeConstant {
    public static final int ALARM_TYPE_UN_KNOW = 0; // 未知
    public static final int ALARM_TYPE_SHAKING = 1;//震动报警
    public static final int ALARM_TYPE_BATTERY_BREAK = 2;//断电报警
    public static final int ALARM_TYPE_POWER_LACK = 3;//内电低电报警
    public static final int ALARM_TYPE_SOS = 4;//SOS求救
    public static final int ALARM_TYPE_OVER_SPEED = 5;//超速报警
    public static final int ALARM_TYPE_GEO_OUT = 6;//出围栏报警
    public static final int ALARM_TYPE_CAR_MOVED = 7;//位移报警
    public static final int ALARM_TYPE_POWER_LACK_EX = 8;//外电低电报警
    public static final int ALARM_TYPE_EXIT_GEO_EX = 9;//出区域报警
    public static final int ALARM_TYPE_TEAR_DOWN = 10;//拆机报警
    public static final int ALARM_TYPE_LIGHT = 11;//光感报警
    public static final int ALARM_TYPE_ELE = 12;//磁感报警
    public static final int ALARM_TYPE_TEAR = 13;//防拆报警
    public static final int ALARM_TYPE_BLE = 14;//蓝牙报警
    public static final int ALARM_TYPE_SIGNAL = 15;//信号屏蔽报警
    public static final int ALARM_TYPE_WEI_CELL = 16;//伪基站报警
    public static final int ALARM_TYPE_GEO_IN = 17;//入围栏报警
    public static final int ALARM_TYPE_MACHINE_IN = 18;//入围栏报警（终端判定）
    public static final int ALARM_TYPE_MACHINE_OUT = 19;//出围栏报警（终端判定）
    public static final int ALARM_TYPE_DOOR_OPENED = 20;//车门打开报警(不再使用，前端屏蔽了)
    public static final int ALARM_TYPE_ACC_TIMEOUT = 21;// 疲劳驾驶

    public static final int ALARM_TYPE_USERFENCE_IN = 22;//进入二押点
    public static final int ALARM_TYPE_USERFENCE_OUT = 23;//出二押点
    public static final int ALARM_TYPE_USERFENCE_STOP = 24;//二押点停留超时
    public static final int ALARM_TYPE_OFFLINE = 25;//终端离线告警
    public static final int ALARM_TYPE_CARRFENCE_IN = 26;//入围栏报警（风控专用）
    public static final int ALARM_TYPE_CARRFENCE_OUT = 27;//出围栏报警（风控专用）

    // 入电子围栏告警，合并17，18，22，26
    public static final int ALARM_TYPE_FENCE_IN = 28;
    // 出电子围栏告警，合并6，19，23，27
    public static final int ALARM_TYPE_FENCE_OUT = 29;

    public static final int ALARM_TYPE_OIL_CHANGE = 30;//主油量变化告警
    public static final int ALARM_TYPE_ACC_OPEN = 31;//ACC打火报警
    public static final int ALARM_TYPE_ACC_CLOSE = 32;//ACC熄火报警
    public static final int ALARM_TYPE_CRASH = 33;//碰撞报警

    public static final int ALARM_TYPE_TEMPERATURE_HIGH = 40; // 高温报警

    public static final int ALARM_TYPE_TEMPERATURE_LOW = 45; // 低温报警

    public static final int ALARM_TYPE_UNDERVOLTAGE = 55; // 欠压报警

    /**急加速报警*/
    public static final int ALARM_TYPE_ACCELERATION = 70;
    /**急减报警*/
    public static final int ALARM_TYPE_SLOW_DOWN = 71;
    /**急转弯报警*/
    public static final int ALARM_TYPE_SHARP_TURN = 72;
    /** 声控报警 */
    public static final int ALARM_TYPE_VOICE_OPERATED = 76;

    /** 终端拔出报警 */
    public static final int ALARM_TYPE_TERMINAL_UNPLUGGED = 77;
    /** 终端插入报警 */
    public static final int ALARM_TYPE_TERMINAL_INSERT = 78;
    /** 拖车报警 */
    public static final int ALARM_TYPE_TRAILER = 79;

    public static final int ALARM_TYPE_CTP = 80;//接打电话报警

    public static final int ALARM_TYPE_SA = 81;//抽烟报警

    public static final int ALARM_TYPE_DDA = 82;//分神驾驶报警

    public static final int ALARM_TYPE_DAA = 83;//驾驶员异常报警

    public static final int ALARM_TYPE_FDA = 85;//车道偏离报警

    public static final int ALARM_TYPE_ACD = 86;//车距过近报警

    /**
     * 视频信号丢失
     */
    public static final int ALARM_TYPE_VIDEO_SIGNAL_LOSS = 87;
    /**
     * 视频画面遮挡
     */
    public static final int ALARM_TYPE_OCCLUDED_VIDEO_PICTURE = 88;
    /**
     * 存储单元故障
     */
    public static final int ALARM_TYPE_STORAGE_UNIT_FAILURE = 89;
    public static final int ALARM_TYPE_FD = 90;// 疲劳驾驶
    public static final int ALARM_TYPE_FCW = 91;//前向碰撞报警
    /** AC开 */
    public static final int ALARM_TYPE_AC_ON = 92;
    /** AC关 */
    public static final int ALARM_TYPE_AC_OFF = 93;
    /** 车门开 */
    public static final int ALARM_TYPE_DOOR_OPEN = 94;
    /** 车门关 */
    public static final int ALARM_TYPE_DOOR_CLOSE = 95;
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
    public static final Integer ALARM_TYPE_LABEL_TEMPERATURE_HIGH = 116;
    /**
     * 子标签低温报警
     */
    public static final Integer ALARM_TYPE_LABEL_TEMPERATURE_LOW = 117;
    /** 侧翻报警 */
    public static final Integer ALARM_TYPE_ROLLOVER_ALERT = 118;
    /** 轻微碰撞报警 */
    public static final int ALARM_TYPE_SLIGHT_COLLISION = 122;
    /** 中等碰撞报警 */
    public static final int ALARM_TYPE_MEDIUM_COLLISION = 123;
    /** 严重碰撞报警 */
    public static final int ALARM_TYPE_SERIOUS_COLLISION = 124;
    /**
     * 跌落报警
     */
    public static final Integer ALARM_TYPE_FALLING_ALERT = 134;

    /**
     * 落水报警
     */
    public static final Integer ALARM_TYPE_FALL_INTO_WATER = 136;

}
