package com.swd.ljdw.commons.constant;

import java.util.Arrays;
import java.util.List;

/**
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月4日 上午9:06:22
*/  
public class PositionEumDef {
    //未定位
    public static Integer POINT_TYPE_UNKNOWN = 0;
    //GPS定位
    public static Integer POINT_TYPE_GPS = 1;
    //北斗定位
    public static Integer POINT_TYPE_BEIDOU = 2;
    //基站定位
    public static Integer POINT_TYPE_CELL = 3;
    //WIFI
    public static Integer POINT_TYPE_WIFI = 4;
    /**10天*/
    public static Integer POSITION_BACK_OFFSET_MIN = 10*24*60;
    
    public static Integer POSITION_BACK_OFFSET_30MIN = 30;
    /**5分钟*/
    public static Integer POSITION_FORWORD_OFFSET_MIN = 5;
    /** 首次定位时间允许晚于激活时间的时长，单位：分钟 */
    public static Integer FIRST_POSITION_DELAY_MIN = 3;
    
    //扩展字段的属性名
    /** 电量百分比,案例power=80 */
    public static String Ext_Power_Percent = "power";
    
    //电压 毫伏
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

    //湿度百分比
    public static String EXT_HUMIDITY = "humidity";

    /**主油箱油量百分比 */
    public static String Ext_Oil_Percent = "ob";
    
    /**主油箱油量 升 */
    public static String Ext_Oil_Volum = "ov";
    
    /**副油箱油量百分比 */
    public static String Ext_Oil_Percent1 = "ob1";
    
    /**副油箱油量 升 */
    public static String Ext_Oil_Volum1 = "ov1";
    
    /**电阻值*/
    public static String Ext_Resistance = "res";
    /**副油箱电阻值*/
    public static String Ext_Resistance_EX = "resex";
    
    /**
     * 副油箱开关状态
     */
    public static String EXT_AUXILIARY_TANK_SWITCH = "auxSwitch";
    
    /**
     * 副油箱开关 开
     */
    public static Integer EXT_AUXILIARY_TANK_SWITCH_ON_VAL = 0;
    /**
     * 副油箱开关 关
     */
    public static Integer EXT_AUXILIARY_TANK_SWITCH_OFF_VAL = 1;
    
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

    /**
     * 油电状态：1.恢复油电 0.断油电
     */
    public static String EXT_OIL_ELECTRICITY_STATUS = "oes";
    /** 恢复油电 */
    public static String EXT_OIL_ELECTRICITY_ON = "1";
    /** 断油电 */
    public static String EXT_OIL_ELECTRICITY_OFF = "0";
    
    /**静止速度阀值*/
//    public static int static_speed_valve = 10;
    
    /**油箱电阻默认值 当为默认值时，不算油量*/
    public static int OIL_VALUE= 0;
    /**油箱电阻默认值1920*/
    public static int OIL_VALUE_EX=1920;

    //punch 上下班打卡状态
    //1表示上班打卡
    //2表示下班打卡
    public static String Ext_PUNCH_IN_OUT_TIME = "punchTime";
    public static String Ext_PUNCH_IN_OUT_STATUS = "punch";
    public static String Ext_PUNCH_IN = "1";
    public static String Ext_PUNCH_OUT = "2";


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
    public static final List<String> MILEAGE_KEY_LIST = Arrays.asList(EXT_GPS_MILEAGE, EXT_J1939_MILEAGE_1, EXT_J1939_MILEAGE_2,
            EXT_J1939_MILEAGE_3, EXT_J1939_MILEAGE_4, EXT_J1939_MILEAGE_5,
            EXT_OBD_METER_MILEAGE, EXT_OBD_SPEED_MILEAGE, EXT_J1939_MILEAGE_6,
            EXT_J1939_MILEAGE_7, EXT_J1939_MILEAGE_8, EXT_J1939_MILEAGE_9);


    /** GPS速度累计里程 **/
    public static final String EXT_GPS_ACCUMULATED_MILEAGE = "gpsAccumulatedMileage";
    /** OBD速度累计里程 **/
    public static final String EXT_OBD_SPEED_ACCUMULATED_MILEAGE = "obdSpeedAccumulatedMileage";
    /** OBD仪表累计里程 **/
    public static final String EXT_OBD_METER_ACCUMULATED_MILEAGE = "obdMeterAccumulatedMileage";
    public static final List<String> ACCUMULATED_MILEAGE_KEY_LIST = Arrays.asList(EXT_GPS_ACCUMULATED_MILEAGE, EXT_OBD_SPEED_ACCUMULATED_MILEAGE, EXT_OBD_METER_ACCUMULATED_MILEAGE);

    /** 车辆电量 */
    public static final String EXT_VEHICLE_POWER_PERCENT = "vehiclePowerPercent";
    /** 续航里程 (米) */
    public static final String EXT_ENDURANCE_MILEAGE = "enduranceMileage";
    /** 车辆充电状态 */
    public static final String EXT_CHARGING_STATUS = "chargingStatus";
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

    /** ADAS报警标识前缀 格式 ADASIdentity_告警类型id */
    public static final String EXT_ADAS_ALARM_IDENTITY = "ADASIdentity_";
    /** ADAS附件标识前缀 格式 ADASAttachId_报警标识 */
    public static final String EXT_ADAS_ALARM_ATTACH_ID = "ADASAttachId_";

    /** 盲区监测报警标识前缀 格式 BSDIdentity_告警类型id */
    public static final String EXT_BSD_ALARM_IDENTITY = "BSDIdentity_";

    /** DMS附件标识前缀 格式 BSDttachId_报警标识 */
    public static final String EXT_BSD_ALARM_ATTACH_ID = "BSDAttachId_";

    /** DSM报警标识前缀 格式 DSMIdentity_告警类型id */
    public static final String EXT_DSM_ALARM_IDENTITY = "DSMIdentity_";
    /** DSM附件标识前缀 格式 DSMAttachId_报警标识 */
    public static final String EXT_DSM_ALARM_ATTACH_ID = "DSMAttachId_";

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

    public static final String EXT_MEMORY_STATUS1 = "memoryStatus1";

    public static final String EXT_MEMORY_STATUS2 = "memoryStatus2";
    /** 车门状态 */
    public static final String EXT_DOOR = "DOOR";
    public static final String EXT_DOOR_OPEN = "1";
    public static final String EXT_DOOR_CLOSE = "0";

    /** AC状态 */
    public static final String EXT_AC = "AC";
    public static final String EXT_AC_OPEN = "1";
    public static final String EXT_AC_CLOSE = "0";

    /**载重值（单位：t）**/
    public static final String HEAVY_DUTY_VALUE = "heavyDutyValue";
    /**载重电流值（单位：mV）**/
    public static final String HEAVY_DUTY_VOLTAGE = "heavyDutyVoltage";

    /**超速报警阈值*/
    public static final String EXT_OVERSPEED_SWITCH_THRESHOLD = "overspeedThreshold";
    /**超速报警开关*/
    public static final String EXT_OVERSPEED_SWITCH = "overspeedSwitch";

    /** R12L-E 车门状态和AC状态共用一条信号线，不会同时存在 */
    public static final List<String> R12LE_CONFLICT_DATA_LIST = Arrays.asList(EXT_DOOR, EXT_AC);


    /**载重标定标识*/
    public static String EXT_HEAVY_DUTY_MARK = "heavyDutyMark";
    /**蓝牙mac地址信息*/
    public static String EXT_BLUETOOTH = "bluetooth";
    /**蓝牙油箱电阻值*/
    public static String EXT_BLUETOOTH_RES = "res";
    /**副油箱电阻值*/
    public static String Ext_BLUETOOTH_RES_EX = "resex";
    /**蓝牙温度*/
    public static String EXT_BLUETOOTH_TEMPERATURE = "t";
    /**蓝牙电压*/
    public static String  EXT_BLUETOOTH_VOLTAGE = "v";
    /**蓝牙mac*/
    public static String  EXT_BLUETOOTH_MAC = "mac";

    /**
     * 门磁状态
     */
    public static final String DOOR_CONTACT_STATE = "dc";

    /**
     * 门磁1状态
     */
    public static final String DOOR_CONTACT_1_STATE = "dc1";

    /**
     * 门磁2状态
     */
    public static final String DOOR_CONTACT_2_STATE = "dc2";

    /**
     * 门磁1名称
     */
    public static final String DOOR_CONTACT_1_NAME = "dcn1";

    /**
     * 门磁2名称
     */
    public static final String DOOR_CONTACT_2_NAME= "dcn2";

    /**
     * 蓝牙业务类型
     */
    public static final String BLUETOOTH_BIZ_TYPE = "bt";
    /**
     * GPS卫星平均值
     */
    public static final String GPS_SATELLITE_AVG = "gpsStAvg";
    /**
     * 北斗卫星平均值
     */
    public static final String BDS_SATELLITE_AVG = "bdsStAvg";
    /**
     * GLONASS卫星平均值
     */
    public static final String GLONASS_SATELLITE_AVG = "glonSaAvg";
    /**
     * GALILEO卫星平均值
     */
    public static final String GALILEO_SATELLITE_AVG = "galSaAvg";
    /**
     *  GSM 信号强度（范围0~31）
     */
    public static final String GMS_SIGNAL_LEVEL ="gmsSgLevel";
    /**
     *  GNSS 定位锁定卫星颗数（仅 GPS 卫星）
     */
    public static final String GNSS_SATELLITE_CNT ="gnssSaCnt";

    //北斗定位
    public static Integer POINT_TYPE_EBIDOU = 2;
    //差分定位
    public static Integer POINT_TYPE_DIFFERENTIAL = 5;
    //蓝牙 不支持
    public static Integer POINT_TYPE_BLUETOOTH = 6;
    public static String EXT_POINT_DATE_BLUETOOTH = "pointDt";

    /**工作模式*/
    public static String Ext_Work_Mode = "workMode";
    /**
     * 蓝牙标签信息
     */
    public static String Ext_Bluetooth_Tag = "bt_";
    /**
     * 录音状态 0：无录音；1：持续录音；2：声控录音；3：手动录音
     */
    public static String Ext_Recoding_Status = "recode_status";
    /**载重电压值*/
    public static String EXT_HEAVY_DUTY_VOLTAGE = "heavyDutyVoltage";


    //视频设备判断TF卡状态信息
    public static String MEMORY_STATUS_KEY = "memoryStatus";

    /**
     * V6/V7Pro/V8/V8Pro设备TF卡状态信息
     */
    public static String MEMORY_STATUS1_KEY = "memoryStatus1";
    public static String MEMORY_STATUS2_KEY = "memoryStatus2";

    /**
     * G612设备定位优先方式
     */
    public static String POSITION_FIRST_MODE_KEY = "positionFirstModeKey";

    /**
     * G612设备声控录音开关
     */
    public static String VOICE_ACTIVATED_RECORDING_SWITCH_KEY = "voiceActivatedRecordingSwitchKey";

    /** 终端充电状态 */
    public static final String EXT_TERMINAL_CHARGING_STATUS = "terminalChargingStatus";
    /** 已接电源充电 */
    public static final String EXT_TERMINAL_CHARGING_STATUS_CHARGING = "1";
    /** 未接电源充电 */
    public static final String EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING = "0";

    /** 动力电池充放电电流（mA） */
    public static final String EXT_CHARGING_AND_DISCHARGING_CURRENT = "chargingAndDischargingCurrent";
    /** 驱动电机转速(Rpm) */
    public static final String EXT_ROTATIONAL_SPEED = "rotationalSpeed";

    /** 脚刹 */
    public static final String EXT_FOOT_BRAKE = "footBrake";
    /** 踩下脚刹 */
    public static final String EXT_FOOT_BRAKE_ON = "1";
    /** 松开脚刹 */
    public static final String EXT_FOOT_BRAKE_OFF = "0";

    /** 手刹 */
    public static final String EXT_HAND_BRAKE = "handBrake";
    /** 拉起手刹 */
    public static final String EXT_HAND_BRAKE_ON = "1";
    /** 松开手刹 */
    public static final String EXT_HAND_BRAKE_OFF = "0";

    /** 档位 */
    public static final String EXT_GEAR = "gear";
    public static final String EXT_GEAR_P = "P";
    public static final String EXT_GEAR_R = "R";
    public static final String EXT_GEAR_N = "N";
    public static final String EXT_GEAR_D = "D";
    public static final String EXT_GEAR_1 = "1";
    public static final String EXT_GEAR_2 = "2";
    public static final String EXT_GEAR_3 = "3";
    public static final String EXT_GEAR_4 = "4";
    public static final String EXT_GEAR_5 = "5";
    public static final String EXT_GEAR_6 = "6";
    public static final String EXT_GEAR_M = "M";
    public static final String EXT_GEAR_S = "S";

    /** 电机温度（°C） */
    public static final String EXT_MOTOR_TEMPERATURE = "motorTemperature";
    /** 电池总电压（mv） */
    public static final String EXT_VEHICLE_VOLTAGE = "vehicleVoltage";


    //S24L

    /**
     * 无线通信网络信号强度
     */
    public static final String WIRELESS_NETWORK_STRENGTH = "wirelessNetworkStrength";

    /**
     * 总定位卫星数
     */
    public static final String OVER_ALL_CNT= "overallCnt";

    /**
     * gps卫星数
     */
    public static final String GPS_CNT= "gpsCnt";

    /**
     * 北斗卫星数
     */
    public static final String BEIDOU_CNT= "beidouCnt";

    /** 故障码个数 */
    public static final String EXT_DTC_CNT = "DTC_CNT";
    /** 故障码状态 “0”代表未点亮，“1”代表点亮。 */
    public static final String EXT_DTC_STAT= "DTC_STAT";
    /** 发动机负荷计算值(%) */
    public static final String EXT_CLV= "CLV";
    /** 冷却液温度(°C) */
    public static final String EXT_ECT= "ECT";
    /** 长期燃油修正(%) */
    public static final String EXT_LT= "LT";
    /** 进气歧管绝对压力(kPa) */
    public static final String EXT_MAP= "MAP";
    /** 发动机转速(rpm) */
    public static final String EXT_RPM= "RPM";
    /** 第一缸点火正时提前角(%) */
    public static final String EXT_IAA_1 = "IAA1";
    /** 进气温度(°C) */
    public static final String EXT_IAT= "IAT";
    /** 绝对节气门位置(%) */
    public static final String EXT_TP= "TP";
    /** 大气压力(kPa) */
    public static final String EXT_BARO= "BARO";
    /** 环境温度(°C) */
    public static final String EXT_AT= "AT";
    /** 车速(Km/h) */
    public static final String EXT_SPEED = "SPEED";
    /** 燃油压力(kPa)（机油压力计量） */
    public static final String EXT_FUEL_PRESSURE = "FP";
    /** 油料使用率(L/h) */
    public static final String EXT_FUEL_USAGE_RATE = "FUR";
    /** 空气流量(g/s) */
    public static final String EXT_AIR_FLOW = "AF";
    /** 发动机实时负载(%) */
    public static final String EXT_REALTIME_ENGINE_LOAD = "REL";
    /** 车辆VIN码 */
    public static final String EXT_VIN = "VIN";

    /**总里程时长*/
    public static final String EXT_DRIVING_TIME = "totalMileage";

    /**
     * 步数
     */
    public static final String STEP_NUMBER = "stepNumber";

    /**5分钟*/
    public static Integer POSITION_FOREWORD_OFFSET_MIN = 5;

    /**
     * 运动状态
     */
    public static final String EXT_MOVING_STATUS = "movingStatus";
    /**
     * 运动时长
     */
    public static final String EXT_MOVING_TIME = "movingTime";

    /**
     * 充电模式
     */
    public static final String EXT_CHARGING_MODE = "chargingMode";
    /**
     * 平台默认充电模式
     */
    public static final String EXT_CHARGING_MODE_0 = "0";
    /**
     * 车载充电
     */
    public static final String EXT_CHARGING_MODE_1 = "1";
    /**
     * Type-C充电
     */
    public static final String EXT_CHARGING_MODE_2 = "2";
    /**
     * 太阳能充电
     */
    public static final String EXT_CHARGING_MODE_3 = "3";

    /**
     *  GSM 信号强度【 1：无信号 2：一格信号 3：两格信号 4：三格信号 5：满格信号 】
     */

    public static final Integer GMS_SIGNAL_LEVEL_NOSIGNAL =1;

    public static final Integer GMS_SIGNAL_LEVEL_ONE_GRID =2;

    public static final Integer GMS_SIGNAL_LEVEL_TWO_GRID =3;

    public static final Integer GMS_SIGNAL_LEVEL_THREE_GRID =4;

    public static final Integer GMS_SIGNAL_LEVEL_FULL_GRID =5;

    /**
     * 卫星模组ID
     */
    public static final String SATELLITE_MODULE_ID = "satelliteId";

    /** 蜂窝网络 */
    public static String CELLULAR_NETWORKS = "0";
    /** 卫星通讯 */
    public static String SATELLITE_COMMUNICATIONS = "1";

}
