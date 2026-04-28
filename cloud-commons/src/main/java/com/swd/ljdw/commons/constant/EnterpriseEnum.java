package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Jaffer
 */
@Getter
public enum EnterpriseEnum {
    /**
     * 经销商
     */
    DISTRIBUTOR(0),
    /**
     * 服务商
     */
    SERVICE_PROVIDER(1),
    /**
     * 政企
     */
    GOVERNMENT_OR_ENTERPRISE(2),
    /** 普通用户 */
    COMMON_USER(3),
    ;


    private Integer entType;
    
    public static List<Integer> getEntTypeList(){
        return Arrays.stream(values()).map(EnterpriseEnum::getEntType).collect(Collectors.toList());
    }

    EnterpriseEnum(int entType) {
        this.entType = entType;
    }

    public Integer getEntType() {
        return entType;
    }

    public void setEntType(Integer entType) {
        this.entType = entType;
    }

}
