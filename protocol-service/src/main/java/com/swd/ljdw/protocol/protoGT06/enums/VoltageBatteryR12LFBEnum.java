package com.swd.ljdw.protocol.protoGT06.enums;

import java.util.Objects;

/**
 * @Description R12L-FB电压范围值
 * @Author ZCone
 * @Since 2023/8/2 17:58
 */
public enum VoltageBatteryR12LFBEnum {
    /** R12L-FB电压范围值 */
    POWER_100("100", 53),
    POWER_95("95", 52),
    POWER_90("90", 51),
    POWER_85("85", 50),
    POWER_80("80", 49),
    POWER_75("75", 48),
    POWER_70("70", 47),
    POWER_65("65", 46),
    POWER_60("60", 45),
    POWER_55("55", 44),
    POWER_50("50", 43),
    POWER_45("45", 42),
    POWER_40("40", 41),
    POWER_35("35", 40),
    POWER_30("30", 39),
    POWER_25("25", 38),
    POWER_20("20", 37),
    POWER_15("15", 36),
    POWER_10("10", 35),
    POWER_5("5", 34),
    POWER_0("0", 33),
    ;

    private String batteryPercent;
    private Integer voltage;

    VoltageBatteryR12LFBEnum(String batteryPercent, Integer voltage) {
        this.batteryPercent = batteryPercent;
        this.voltage = voltage;
    }

    public String getBatteryPercent() {
        return batteryPercent;
    }

    public Integer getVoltage() {
        return voltage;
    }

    public static String getByVoltage(Integer voltage) {
        if (voltage >= POWER_100.getVoltage()) {
            return POWER_100.getBatteryPercent();
        }
        if (voltage <= POWER_0.getVoltage()) {
            return POWER_0.getBatteryPercent();
        }
        for (VoltageBatteryR12LFBEnum voltageBatteryEnum : VoltageBatteryR12LFBEnum.values()) {
            if (Objects.equals(voltage, voltageBatteryEnum.voltage)) {
                return voltageBatteryEnum.batteryPercent;
            }
        }
        return null;
    }

}
