package com.swd.ljdw.device.enums;

/**
 *
 * @author zzc
 * 2021年9月8日 下午13:46:00
 */
public enum AlarmTypeEnum {
    //报警类型枚举
    UNKNOWN_ALARM(0,"未知告警","Unknown alarm"),
    VIBRATION_ALARM(1,"震动报警","Vibration Alarm"),
    POWER_DISCONNECT_ALARM(2,"断电报警","Power disconnect alarm"),
    LOW_BATTERY_ALARM(3,"低电报警","Low battery alarm"),
    SOS_ALARM(4,"SOS求救","SOS alarm"),
    OVERSPEED_ALARM(5,"超速报警","Overspeed alarm"),
    GEO_FENCE_OUT_ALARM(6,"出围栏报警","GEO Fence Out Alarm"),
    DISPLACEMENT_ALARM(7,"位移报警", "Displacement alarm"),
    EXTERNAL_LOW_BATTERY_ALARM(8,"外电低电报警","External low battery alarm"),
    OUT_OF_AREA_ALARM(9,"出区域报警","Out of area alarm"),
    DISASSEMBLE_ALARM(10,"拆机报警", "Disassemble alarm"),
    LIGHT_SENSING_ALARM(11,"光感报警", "Light sensing alarm"),
    MAGNETIC_SENSING_ALARM(12,"磁感报警", "Magnetic sensing alarm"),
    DISMANTAL_ALARM(13,"防拆报警", "Dismantal alarm"),
    BLUETOOTH_ALARM(14,"蓝牙报警", "Bluetooth alarm"),
    SIGNAL_SHIELDING_ALARM(15,"信号屏蔽报警", "Signal shielding alarm"),
    FALSE_BASE_STATION_ALARM(16,"伪基站报警", "False base station alarm"),
    GEO_FENCE_IN_ALARM(17,"入围栏报警", "Geo fence in alarm"),
    GEO_FENCE_IN_ALARM2(18,"入围栏报警", "Geo fence in alarm"),
    GEO_FENCE_OUT_ALARM2(19,"出围栏报警", "Geo fence out alarm"),
    DOOR_OPEN_ALARM(20,"车门打开报警", "Door-open alarm"),
    FATIGUE_DRIVING(21,"疲劳驾驶", "Fatigue driving"),
    ENTRY_MORTGAGE_POINT(22,"入二押点告警", "Entry Mortgage Point"),
    EXIT_MORTGAGE_POINT(23,"出二押点告警", "Exit Mortgage Point"),
    MORTGAGE_POINT_STAY(24,"停留超时告警", "Mortgage Point stay"),
    TERMINAL_OFFLINE(25,"离线告警", "Terminal offline"),
    GEO_FENCE_IN_ALARM3(26,"入围栏告警", "Geo fence in alarm"),
    GEO_FENCE_IN_ALARMNEW(28,"入电子围栏告警", "Enter electronic fence alarm"),
    GEO_FENCE_OUT_ALARMNEW(29,"出电子围栏告警", "An electronic fence alarm is generated"),
    GEO_FENCE_OUT_ALARM3(27,"出围栏告警", "Geo fence out alarm"),
    OIL_CAPACITY_ALARM(30,"油量告警", "Oil capacity alarm"),
    ACC_ON_ALARM(31,"ACC开报警", "ACC On Alarm"),
    ACC_OFF_ALARM(32,"ACC关报警", "ACC Off Alarm"),
    COLLISION_ALARM(33,"碰撞报警", "Collision alarm"),
    LATE_FOR_WORK_ALARM(34,"上班迟到报警", "Late For Work Alarm"),
    LEAVE_WORK_EARLY_ALARM(35,"下班早退报警", "Leave Work Early Alarm"),
    TILT_ALARM(37,"倾斜报警", "Tilt alarm"),
    HOCHTEMPERATUR_ALARM(40,"高温报警", "Hochtemperatur Alarm"),
    NIEDRIGTEMPERATUR_ALARM(45,"低温报警", "Niedrigtemperatur Alarm"),
    OVERVOLTAGE_ALARM(50,"过压报警", "Overvoltage Alarm"),
    UNDERVOLTAGE_ALARM(55,"欠压报警", "Undervoltage Alarm"),
    PARKING_ALARM(60,"停车报警", "Parking Alarm"),
    RAPID_ACCELERATION_ALARM(70,"急加速报警", "Rapid acceleration alarm"),
    RAPID_DECELERATION_ALARM(71,"急减速报警", "Rapid deceleration alarm"),
    SHARP_TURN_ALARM(72,"急转弯报警", "Sharp turn alarm"),
    PATH_PLANNING_DEVIATION_ALARM(73,"路径规划偏离报警", "Path planning deviation alarm"),
    PATH_PLANNING_OVERSPEED_ALARM(74,"路径规划超速报警", "Path planning overspeed alarm");


    private Integer code;
    private String cn;
    private String en;

    AlarmTypeEnum(Integer code, String cn, String en) {
        this.code = code;
        this.cn = cn;
        this.en = en;
    }

    public static String getEnValueByCode(int code){
        for (AlarmTypeEnum item : AlarmTypeEnum.values()) {
            if(item.code == code){
                return item.en;
            }
        }
        return "";
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getCn() {
        return cn;
    }

    public void setCn(String cn) {
        this.cn = cn;
    }

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }
}
