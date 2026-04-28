package com.swd.ljdw.protocol.protoJT794.enums;

import com.swd.ljdw.protocol.constant.LocationEumDef;

/**
 * @author lrk
 * @date 2025/12/22
 **/
public enum VideoGmsSignalLevel {

    NO_SIGNAL(-1, -1),
    ONE_GRID(0, 10),
    TWO_GRID(11, 20),
    THREE_GRID(21, 30),
    FULL_GRID(31, 31);

    private final int min;
    private final int max;

    VideoGmsSignalLevel(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public static String getLevelByValue(int signalValue) {
        for (VideoGmsSignalLevel level : values()) {
            if (level != NO_SIGNAL && signalValue >= level.min && signalValue <= level.max) {
                return String.valueOf(level.getGridCode());
            }
        }
        return String.valueOf(NO_SIGNAL.getGridCode());
    }

    private int getGridCode() {
        switch (this) {
            case ONE_GRID:
                return LocationEumDef.GMS_SIGNAL_LEVEL_ONE_GRID;
            case TWO_GRID:
                return LocationEumDef.GMS_SIGNAL_LEVEL_TWO_GRID;
            case THREE_GRID:
                return LocationEumDef.GMS_SIGNAL_LEVEL_THREE_GRID;
            case FULL_GRID:
                return LocationEumDef.GMS_SIGNAL_LEVEL_FULL_GRID;
            default:
                return LocationEumDef.GMS_SIGNAL_LEVEL_NOSIGNAL;
        }
    }
}
