package com.swd.ljdw.location.constant;

public enum FuelTankTypeEnum {
    MAIN_FUEL_TANK(0, "主油箱"),
    DROP_TANKS(1, "副油箱"),
    ;

    private final Integer type;
    private final String desc;

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    FuelTankTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }
}
