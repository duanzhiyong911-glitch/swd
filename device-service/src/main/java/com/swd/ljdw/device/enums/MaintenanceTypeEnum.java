package com.swd.ljdw.device.enums;

import lombok.Getter;

/**
 * @author 20438
 */

@Getter
public enum MaintenanceTypeEnum {
    COMBINED(0, "综合保养"),
    MILEAGE(1, "里程保养"),
    DATE(2, "日期保养");

    private final Integer type;
    private final String name;

    MaintenanceTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

}
