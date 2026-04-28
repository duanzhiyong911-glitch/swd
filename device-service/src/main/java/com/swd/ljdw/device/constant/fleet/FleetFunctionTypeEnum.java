package com.swd.ljdw.device.constant.fleet;

/**
 * @author admin
 */

public enum FleetFunctionTypeEnum {
    /**
     * 功能枚举
     */
    LOCK_CAR(1,"锁定"),
    WAIT_CAR(2,"停车"),
    ;
    /**
     * 功能类型
     */
    private Integer functionType;
    /**
     * 功能名称
     */
    private String functionName;

    FleetFunctionTypeEnum(Integer functionType, String functionName) {
        this.functionType = functionType;
        this.functionName = functionName;
    }

    public Integer getFunctionType() {
        return functionType;
    }

    public void setFunctionType(Integer functionType) {
        this.functionType = functionType;
    }

    public String getFunctionName() {
        return functionName;
    }

    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }
}
