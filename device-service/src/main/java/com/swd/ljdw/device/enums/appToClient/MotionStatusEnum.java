package com.swd.ljdw.device.enums.appToClient;

/**
 * @author Jaffer
 */

public enum MotionStatusEnum {
    /**
     * 设备状态：1.运动，2.静止，3.未定位，4.离线，5怠速
     */
    MOVEMENT(1),
    STATIC(2),
    NOT_LOCATED(3),
    OFFLINE(4),
    IDLING(5)
    ;
    private final Integer motionStatus;

    MotionStatusEnum(Integer motionStatus) {
        this.motionStatus = motionStatus;
    }
    public Integer getMotionStatus() {
        return motionStatus;
    }
}
