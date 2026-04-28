package com.swd.ljdw.device.enums;

/**
 * @author Jaffer
 */

public enum DeviceImageType {
    /**
     * 车辆照片
     */
    CAR_IMAGE("车辆照片", 1);
    private final String typeName;
    private final Integer type;

    DeviceImageType(String typeName, Integer type) {
        this.typeName = typeName;
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public Integer getType() {
        return type;
    }
}
