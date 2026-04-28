package com.swd.ljdw.protocol.protoGT06.enums;

public enum VoltageBatteryS16LExEnum {
    POWER_100("100", Integer.MAX_VALUE, 408),
    POWER_90("90", 408, 403),
    POWER_80("80", 403, 398),
    POWER_70("70", 398, 392),
    POWER_60("60", 392, 386),
    POWER_50("50", 386, 380),
    POWER_40("40", 380, 373),
    POWER_30("30", 373, 366),
    POWER_20("20", 366, 358),
    POWER_10("10", 358, 350),
    POWER_1("1", 350, 345),
    POWER_0("0", 345, -1),
    ;


    private String batteryPercent;
    private Integer upperVoltage;
    private Integer flourVoltage;

    VoltageBatteryS16LExEnum(String batteryPercent, Integer upperVoltage, Integer floorVoltage) {
        this.batteryPercent = batteryPercent;
        this.upperVoltage = upperVoltage;
        this.flourVoltage = floorVoltage;
    }

    public static String getByVoltage(Integer voltage) {
        for (VoltageBatteryS16LExEnum voltageBatteryEnum : VoltageBatteryS16LExEnum.values()) {

            if (voltageBatteryEnum.upperVoltage.compareTo(voltage) > 0 && voltageBatteryEnum.flourVoltage.compareTo(voltage) <= 0) {
                return voltageBatteryEnum.batteryPercent;
            }
        }
        return null;
    }
}
