package com.swd.ljdw.alarm.constant;

public class LocationEumDef {
    //未定位
    public static Integer POINT_TYPE_UNKOWN = 0;
    //GPS定位
    public static Integer POINT_TYPE_GPS = 1;
    //北斗定位
    public static Integer POINT_TYPE_EBIDOU = 2;
    //基站定位
    public static Integer POINT_TYPE_CELL = 3;
    //WIFI
    public static Integer POINT_TYPE_WIFI = 4;
    //差分定位
    public static Integer POINT_TYPE_DIFFERENTIAL = 5;
    //蓝牙 不支持
    public static Integer POINT_TYPE_BLUETOOTH = 6;

    //扩展字段的属性名
    /** 电量百分比,案例power=80（内置电源、备用电源） */
    public static String Ext_Power_Percent = "power";

    //电压 毫伏（外接电源）
    public static String Ext_Voltage = "v";
    //电压 毫伏（内置电源、备用电源)
    public static String Ext_Back_Up_Voltage = "bak_v";

    //一路温度 摄氏度
    public static String Ext_Temperature = "t";
    //二路温度 摄氏度
    public static String Ext_Temperature1 = "t1";
    //三路温度 摄氏度
    public static String Ext_Temperature2 = "t2";
    //四路温度 摄氏度
    public static String Ext_Temperature3 = "t3";
    /**主油箱油量百分比 */
    public static String Ext_Oil_Percent = "ob";

    /**主油箱油量 升 */
    public static String Ext_Oil_Volum = "ov";

    /**副油箱油量百分比 */
    public static String Ext_Oil_Percent1 = "ob1";

    /**副油箱油量 升 */
    public static String Ext_Oil_Volum1 = "ov1";
    /**主油箱电阻值*/
    public static String Ext_Resistance = "res";
    /**副油箱电阻值*/
    public static String Ext_Resistance_EX = "resex";

    //s 表示当前状态，
    //0表示acc 关，
    //1表示acc开速度为0, 
    //2表示acc开速度不为0
    public static String Ext_Acc_Status = "s";

    public static Integer Ext_Acc_Off = 0;

    public static Integer Acc_On_Stop = 1;

    public static Integer Acc_On_Move = 2;

    //st 表示状态起始时间
    //是一个utc0的时间（秒）
    public static String Ext_UTCTime = "st";

    //punch 上下班打卡状态
    //1表示上班打卡
    //2表示下班打卡
    public static String Ext_PUNCH_IN_OUT_TIME = "punchTime";
    public static String Ext_PUNCH_IN_OUT_STATUS = "punch";

    public static String Ext_PUNCH_IN = "1";

    public static String Ext_PUNCH_OUT = "2";

    //湿度百分比
    public static String EXT_HUMIDITY = "humidity";

    /** GPS总里程(累计) **/
    public static final String EXT_GPS_MILEAGE = "gpsMileage";
    /** 其他1[J1939里程算法1] **/
    public static final String EXT_J1939_MILEAGE_1 = "J1939Mileage1";
    /** 其他2[J1939里程算法2] **/
    public static final String EXT_J1939_MILEAGE_2 = "J1939Mileage2";
    /** 其他3[J1939里程算法3] **/
    public static final String EXT_J1939_MILEAGE_3 = "J1939Mileage3";
    /** 其他4[J1939里程算法4] **/
    public static final String EXT_J1939_MILEAGE_4 = "J1939Mileage4";
    /** 其他5[J1939里程算法5] **/
    public static final String EXT_J1939_MILEAGE_5 = "J1939Mileage5";
    /** OBD仪表里程 **/
    public static final String EXT_OBD_METER_MILEAGE = "obdMeterMileage";
    /** OBD速度里程 **/
    public static final String EXT_OBD_SPEED_MILEAGE = "obdSpeedMileage";
    /** 其他6[J1939里程算法6] **/
    public static final String EXT_J1939_MILEAGE_6 = "J1939Mileage6";
    /** 其他7[J1939里程算法7] **/
    public static final String EXT_J1939_MILEAGE_7 = "J1939Mileage7";
    /** 其他8[J1939里程算法8] **/
    public static final String EXT_J1939_MILEAGE_8 = "J1939Mileage8";
    /** 其他9[J1939里程算法9] **/
    public static final String EXT_J1939_MILEAGE_9 = "J1939Mileage9";
    /** ADAS报警标识前缀 格式 ADASIdentity_告警类型id */
    public static final String EXT_ADAS_ALARM_IDENTITY = "ADASIdentity_";
    /** ADAS附件标识前缀 格式 ADASAttachId_报警标识 */
    public static final String EXT_ADAS_ALARM_ATTACH_ID = "ADASAttachId_";
    /** DSM报警标识前缀 格式 DSMIdentity_告警类型id */
    public static final String EXT_DSM_ALARM_IDENTITY = "DSMIdentity_";
    /** DSM附件标识前缀 格式 DSMAttachId_报警标识 */
    public static final String EXT_DSM_ALARM_ATTACH_ID = "DSMAttachId_";
    /** 盲区监测报警标识前缀 格式 BSDIdentity_告警类型id */
    public static final String EXT_BSD_ALARM_IDENTITY = "BSDIdentity_";
    /** DMS附件标识前缀 格式 BSDttachId_报警标识 */
    public static final String EXT_BSD_ALARM_ATTACH_ID = "BSDAttachId_";
    /**
     * 视频信号丢失报警 格式 VideoLossSignalChannel:通道号，
     */
    public static final String EXT_VIDEO_ALARM_LOSS_SIGNAL = "VideoLossSignalChannel";
    /**
     * 视频画面遮挡报警 格式 OccludedVideoChannel:通道号,
     */
    public static final String EXT_VIDEO_ALARM_OCCLUDED_VIDEO = "OccludedVideoChannel";
    /**
     * 存储器故障报警 格式 StorageFailureLocation:存储器位置,存储器位置
     */
    public static final String EXT_VIDEO_ALARM_STORAGE_FAILURE = "StorageFailureLocation";

    /** 车门状态 */
    public static final String EXT_DOOR = "DOOR";
    public static final String EXT_DOOR_OPEN = "1";
    public static final String EXT_DOOR_CLOSE = "0";


    /** AC状态 */
    public static final String EXT_AC = "AC";
    public static final String EXT_AC_OPEN = "1";
    public static final String EXT_AC_CLOSE = "0";

    /** 车辆充电状态 */
    public static final String EXT_CHARGING_STATUS = "terminalChargingStatus";
    /** 初始值 */
    public static final String EXT_CHARGING_STATUS_INIT = "0";
    /** 未充电 */
    public static final String EXT_CHARGING_STATUS_NOT_CHARGING = "1";
    /** 交流充电中 */
    public static final String EXT_CHARGING_STATUS_AC_CHARGING = "2";
    /** 直流充电中 */
    public static final String EXT_CHARGING_STATUS_DC_CHARGING = "3";
    /** 充电完成 */
    public static final String EXT_CHARGING_STATUS_CHARGE_COMPLETE = "4";
    /** 无效 */
    public static final String EXT_CHARGING_STATUS_INVALID = "-1";


    /** 车辆电量 */
    public static final String EXT_VEHICLE_POWER_PERCENT = "vehiclePowerPercent";
}
