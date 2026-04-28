package com.swd.ljdw.protocol.protoGT06.enums;

public enum VoltageBatteryEnum {
    POWER_100("100", "500", "408"),
    POWER_90("90", "408", "400"),
    POWER_80("80", "400", "391"),
    POWER_70("70", "391", "387"),
    POWER_60("60", "387", "381"),
    POWER_50("50", "381", "378"),
    POWER_40("40", "378", "375"),
    POWER_30("30", "375", "373"),
    POWER_20("20", "373", "370"),
    POWER_10("10", "370", "360"),
    POWER_5("5", "360", "355"),
    POWER_0("0", "355", "-1"),
    ;


    private String batteryPercent;
    private String upperVoltage;
    private String flourVoltage;

    VoltageBatteryEnum(String batteryPercent, String upperVoltage, String floorVoltage) {
        this.batteryPercent = batteryPercent;
        this.upperVoltage = upperVoltage;
        this.flourVoltage = floorVoltage;
    }

    public static String getByVoltage(String voltage) {
        for (VoltageBatteryEnum voltageBatteryEnum : VoltageBatteryEnum.values()) {

            if (voltageBatteryEnum.upperVoltage.compareTo(voltage) >= 0 && voltageBatteryEnum.flourVoltage.compareTo(voltage) < 0) {
                return voltageBatteryEnum.batteryPercent;
            }
        }
        return null;
    }
}
