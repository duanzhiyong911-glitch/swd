package com.swd.ljdw.protocol.protoJT794.enums;

import com.swd.ljdw.protocol.constant.LocationEumDef;

/**
 * @author xJh
 * @date 2025/12/4
 **/
public enum GmsSignalLevel {
    NOSIGNAL(-1, -1),
    ONE_GRID(0, 2),
    TWO_GRID(3, 10),
    THREE_GRID(11, 18),
    FULL_GRID(19, 31);

    private final int min;
    private final int max;

    GmsSignalLevel(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public static String getLevelByValue(int signalValue) {
        for (GmsSignalLevel level : values()) {
            if (level != NOSIGNAL && signalValue >= level.min && signalValue <= level.max) {
                return String.valueOf(level.getGridCode());
            }
        }
        return String.valueOf(NOSIGNAL.getGridCode());
    }

    private int getGridCode() {
        switch (this) {
            case ONE_GRID:   return LocationEumDef.GMS_SIGNAL_LEVEL_ONE_GRID;
            case TWO_GRID:   return LocationEumDef.GMS_SIGNAL_LEVEL_TWO_GRID;
            case THREE_GRID: return LocationEumDef.GMS_SIGNAL_LEVEL_THREE_GRID;
            case FULL_GRID:  return LocationEumDef.GMS_SIGNAL_LEVEL_FULL_GRID;
            default:         return LocationEumDef.GMS_SIGNAL_LEVEL_NOSIGNAL;
        }
    }
}
