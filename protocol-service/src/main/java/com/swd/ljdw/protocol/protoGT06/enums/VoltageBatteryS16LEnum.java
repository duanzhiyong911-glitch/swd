package com.swd.ljdw.protocol.protoGT06.enums;

public enum VoltageBatteryS16LEnum {
    POWER_100("100", "500", "400"),
    POWER_90("90", "400", "395"),
    POWER_80("80", "395", "385"),
    POWER_70("70", "385", "380"),
    POWER_60("60", "380", "374"),
    POWER_50("50", "374", "371"),
    POWER_40("40", "371", "368"),
    POWER_30("30", "368", "365"),
    POWER_20("20", "365", "360"),
    POWER_10("10", "360", "355"),
    POWER_1("1", "355", "-1"),
    ;


    private String batteryPercent;
    private String upperVoltage;
    private String flourVoltage;

    VoltageBatteryS16LEnum(String batteryPercent, String upperVoltage, String floorVoltage) {
        this.batteryPercent = batteryPercent;
        this.upperVoltage = upperVoltage;
        this.flourVoltage = floorVoltage;
    }

    public static String getByVoltage(String voltage) {
        for (VoltageBatteryS16LEnum voltageBatteryEnum : VoltageBatteryS16LEnum.values()) {

            if (voltageBatteryEnum.upperVoltage.compareTo(voltage) >= 0 && voltageBatteryEnum.flourVoltage.compareTo(voltage) < 0) {
                return voltageBatteryEnum.batteryPercent;
            }
        }
        return null;
    }
}
