package com.swd.ljdw.commons.constant;

import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * @author zcone
 */
public class CarAlarmSwitchConstant {

    /** 单车告警总开关 */
    public static final Integer CAR_ALARM_SWITCH_ALL = 0;
    /** 超速告警 */
    public static final Integer CAR_ALARM_SWITCH_OVERSPEED = 1;
    /** 电子围栏告警 */
    public static final Integer CAR_ALARM_SWITCH_GEO = 2;
    /** ACC打火告警 */
    public static final Integer CAR_ALARM_SWITCH_ACC_OPEN = 3;
    /** ACC熄火告警 */
    public static final Integer CAR_ALARM_SWITCH_ACC_CLOSE = 4;
    //温度开关
    public static Integer CAR_ALARM_SWITCH_TEMPERATURE = 5;
    /** 低温告警 */
    public static final Integer CAR_ALARM_SWITCH_LOW_TEMPERATURE = 6;
    /** 高温告警 */
    public static final Integer CAR_ALARM_SWITCH_HIGH_TEMPERATURE = 7;
    /** 自定义的静止速度阈值 */
    public static final Integer CAR_ALARM_SWITCH_STATIC_SPEED_VALVE = 8;
    /** 离线告警 */
    public static final Integer CAR_ALARM_SWITCH_OFFLINE = 9;
    /** 疲劳驾驶告警 */
    public static final Integer CAR_ALARM_SWITCH_FATIGUE_DRIVING = 10;
    /** 路径规划偏离报警 */
    public static final Integer CAR_ALARM_SWITCH_OUTSIDE_THE_PATH = 11;
    /** 路径规划超速报警 */
    public static final Integer CAR_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED = 12;
    /** 外电断电告警 */
    public static final Integer CAR_ALARM_SWITCH_BATTERY_BREAK = 13;
    /** 震动报警开关 */
    public static final Integer CAR_ALARM_SWITCH_SHAKING = 14;
    /** SOS求救 */
    public static final Integer CAR_ALARM_SWITCH_SOS = 15;
    /** 油量变化告警 */
    public static final Integer CAR_ALARM_SWITCH_OIL_CHANGE = 16;
    /** 怠速显示开关 */
    public static final Integer CAR_ALARM_SWITCH_IDLE_SHOW_OPEN = 20;
    /** 低电（低压）报警开关 */
    public static final Integer CAR_ALARM_SWITCH_WITHIN_POWER_LACK = 21;
    /** 离线判定*/
    public static final Integer CAR_ALARM_SWITCH_OFFLINE_JUDGMENT = 22;
    /** 位移报警开关 */
    public static Integer CAR_MOVED_SWITCH = 23;
    /** 低压报警开关 */
    public static final Integer CAR_ALARM_SWITCH_LOW_VOLTAGE = 24;
    /** 进围栏报警开关 */
    public static final Integer CAR_ALARM_SWITCH_FENCE_IN = 28;
    /** 出围栏报警开关 */
    public static final Integer CAR_ALARM_SWITCH_FENCE_OUT = 29;
    
    public static Integer CAR_ALARM_SWITCH_PUSH_HIGH_TEMPERATURE = 40;
    
    public static Integer CAR_ALARM_SWITCH_PUSH_LOW_TEMPERATURE = 45;
    
    /**
     * 受限驾驶报警开关
     */
    public static final Integer CAR_ALARM_SWITCH_DRIVE_LIMITATION = 101;
    
    /**
     * 防干扰开关
     */
    public static final Integer CAR_ALARM_SWITCH_JAMMER_SIGNAL_ALERT = 111;

    /** 子标签温度报警总开关 */
    public static final Integer ALARM_SWITCH_LABEL_TEMPERATURE = 26;

    /**
     * 低油开关
     */
    public static final Integer INSUFFICIENT_FUEL_ALERT = 121;

    /**
     * 超载报警开关
     */
    public static final Integer ALARM_TYPE_OVER_LOAD = 127;
    /**
     * 空载报警开关
     */
    public static final Integer ALARM_TYPE_NO_LOAD = 128;
    /**
     * 载重总开关
     */
    public static final Integer LOAD_MAIN_SWITCH = 129;
    /**
     * 停车超时报警 告警开关
     */
    public static final Integer ALARM_SWITCH_PARKING_OVERTIME = 132;
    /**
     * 跌落报警
     */
    public static final Integer ALARM_TYPE_FALLING_ALERT = 134;
    /**
     * 落水报警
     */
    public static final Integer ALARM_TYPE_FALL_INTO_WATER = 136;

    /**
     * 非法开门报警
     */
    public static final Integer ILLEGAL_DOOR_OPEN_ALARM = 137;

    /**
     * 开门超时报警
     */
    public static final Integer DOOR_OPEN_TIMEOUT_ALARM = 138;

    /** 低油报警 */
    public static final Integer CAR_ALARM_SWITCH_INSUFFICIENT_FUEL_ALERT = MachineAlarmSwitch.INSUFFICIENT_FUEL_ALERT;

    public static String CAR_ALARM_OVERSPEED_VALUE_DEFAULT = "120";

    public static final List<Integer> CHECK_VALUE_CAR_ALARM_TYPE = new ArrayList<>(Arrays.asList(CAR_ALARM_SWITCH_OVERSPEED, CAR_ALARM_SWITCH_LOW_TEMPERATURE,
            CAR_ALARM_SWITCH_HIGH_TEMPERATURE, CAR_ALARM_SWITCH_STATIC_SPEED_VALVE, CAR_ALARM_SWITCH_FATIGUE_DRIVING, CAR_ALARM_SWITCH_OIL_CHANGE,
            CAR_ALARM_SWITCH_OFFLINE_JUDGMENT,CAR_ALARM_SWITCH_IDLE_SHOW_OPEN, CAR_ALARM_SWITCH_INSUFFICIENT_FUEL_ALERT,ALARM_TYPE_OVER_LOAD,ALARM_TYPE_NO_LOAD));


    /**
     * 根据设备类型和车辆ID获取默认的汽车报警设置映射
     * <p>
     * 此方法根据设备类型和车辆ID生成一个映射，该映射包含了各种汽车报警开关的默认设置
     * 每个报警类型都对应一个CarAlarmSwitch对象，其中设置了报警是否开启及其描述
     *
     * @param machineType 设备类型，用于确定某些特定报警类型的默认值
     * @param carId 车辆ID，用于创建CarAlarmSwitch对象
     * @return 返回一个映射，键是报警类型代码，值是对应的CarAlarmSwitch对象
     */
    public static Map<Integer/* CarAlarmSwitchConstant */, CarAlarmSwitch> getDefaultMap(Integer machineType, Long carId) {
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = new HashMap<>();

        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OUTSIDE_THE_PATH, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OUTSIDE_THE_PATH, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_THE_PATH_AND_OVER_SPEED, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_BATTERY_BREAK, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_BATTERY_BREAK, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_POWER_LACK, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_WITHIN_POWER_LACK, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_SHAKING, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_SHAKING, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OIL_CHANGE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OIL_CHANGE, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_SOS, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_SOS, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_DRIVE_LIMITATION, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_DRIVE_LIMITATION, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_JAMMER_SIGNAL_ALERT, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_JAMMER_SIGNAL_ALERT, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_VOLTAGE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_VOLTAGE, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_SWITCH_LABEL_TEMPERATURE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_SWITCH_LABEL_TEMPERATURE, true, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_INSUFFICIENT_FUEL_ALERT, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_INSUFFICIENT_FUEL_ALERT, false, StringUtils.EMPTY));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_TYPE_OVER_LOAD, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_OVER_LOAD, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.LOAD_MAIN_SWITCH, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.ILLEGAL_DOOR_OPEN_ALARM, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, false, ""));
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.DOOR_OPEN_TIMEOUT_ALARM, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_NO_LOAD, false, ""));

        // 默认值与设备类型相关
        carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_TEMPERATURE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_TEMPERATURE,
                Objects.equals(machineType, MachineTypeID.W18L) || Objects.equals(machineType, MachineTypeID.W18LC) || Objects.equals(machineType, MachineTypeID.W18LE),
                StringUtils.EMPTY));
        //D80L跌落报警
        if (Objects.equals(machineType, MachineTypeID.D80L)) {
            carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_TYPE_FALLING_ALERT, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_FALLING_ALERT, true, StringUtils.EMPTY));
        }
        //W20L
        if (Objects.equals(machineType, MachineTypeID.W20L)) {
            //落水报警、位移报警、acc开启/关闭
            carAlarmSwitchMap.put(CarAlarmSwitchConstant.ALARM_TYPE_FALL_INTO_WATER, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.ALARM_TYPE_FALL_INTO_WATER, true, StringUtils.EMPTY));
            carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_MOVED_SWITCH, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_MOVED_SWITCH, true, StringUtils.EMPTY));
            carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_OPEN,true , StringUtils.EMPTY));
            carAlarmSwitchMap.put(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE, new CarAlarmSwitch(carId, CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ACC_CLOSE, true, StringUtils.EMPTY));
        }

        return carAlarmSwitchMap;
    }
}
