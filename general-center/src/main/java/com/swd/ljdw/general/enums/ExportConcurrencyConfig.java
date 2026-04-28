package com.swd.ljdw.general.enums;

import com.swd.ljdw.general.constant.ExportTaskConstant;

import java.util.concurrent.Semaphore;

/**
 * @author xJh
 * @date 2025/11/12
 **/
public enum ExportConcurrencyConfig {
    TD_DISTANCE_STA(ExportTaskConstant.ExportType.DISTANCE_STA, 7),
    TD_MILEAGE_STA(ExportTaskConstant.ExportType.MILEAGE_STA, 7),
    DEFAULT(9999, 1000);

    private final Integer type;
    private final Semaphore semaphore;

    ExportConcurrencyConfig(Integer type, int permits) {
        this.type = type;
        this.semaphore = new Semaphore(permits);
    }

    public static ExportConcurrencyConfig getByExportType(Integer exportType) {
        for (ExportConcurrencyConfig config : values()) {
            if (exportType.equals(config.type)) {
                return config;
            }
        }
        return DEFAULT;
    }

    public Semaphore getSemaphore() {
        return semaphore;
    }
}
