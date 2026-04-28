package com.swd.ljdw.device.constant.fleet;

import java.util.HashSet;
import java.util.Set;

/**
 * @author admin
 */

public enum FleetBusinessTypeEnum {
    /**
     * 业务枚举
     */
    SUPPLY_OIL(0,"恢复油电"),
    STOP_OIL(1,"断油电"),
    ;
    /**
     * 业务类型
     */
    private Integer businessType;
    /**
     * 业务名称
     */
    private String businessName;

    FleetBusinessTypeEnum(Integer businessType, String businessName) {
        this.businessType = businessType;
        this.businessName = businessName;
    }

    public static Set<Integer> getAllBusinessTypes() {
        Set<Integer> businessTypes = new HashSet<>();
        for (FleetBusinessTypeEnum type : values()) {
            businessTypes.add(type.getBusinessType());
        }
        return businessTypes;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }
}
