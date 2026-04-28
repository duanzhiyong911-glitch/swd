package com.swd.ljdw.protocol.protoGT06.enums;

/**
 * @author yanzu
 * @description G416和G417电压、电量对应规则
 * @create 2023-11-13 14:37
 **/
public enum VoltageBatteryG416G417Enum {
    POWER_100("100", Integer.MAX_VALUE, 426),
    POWER_90("90", 426, 418),
    POWER_80("80", 418, 411),
    POWER_70("70", 411, 404),
    POWER_60("60", 404, 397),
    POWER_50("50", 397, 391),
    POWER_40("40", 391, 385),
    POWER_30("30", 385, 379),
    POWER_20("20", 379, 373),
    POWER_10("10", 373, 362),
    POWER_1("1", 362, 345),
    POWER_0("0", 345, -1),
    ;


    private String batteryPercent;
    private Integer upperVoltage;
    private Integer flourVoltage;

    VoltageBatteryG416G417Enum(String batteryPercent, Integer upperVoltage, Integer floorVoltage) {
        this.batteryPercent = batteryPercent;
        this.upperVoltage = upperVoltage;
        this.flourVoltage = floorVoltage;
    }

    public static String getByVoltage(Integer voltage) {
        for (VoltageBatteryG416G417Enum voltageBatteryEnum : VoltageBatteryG416G417Enum.values()) {

            if (voltageBatteryEnum.upperVoltage.compareTo(voltage) > 0 && voltageBatteryEnum.flourVoltage.compareTo(voltage) <= 0) {
                return voltageBatteryEnum.batteryPercent;
            }
        }
        return null;
    }
}
