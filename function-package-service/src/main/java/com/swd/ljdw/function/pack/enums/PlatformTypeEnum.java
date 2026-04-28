package com.swd.ljdw.function.pack.enums;

public enum PlatformTypeEnum {

    SIMCARD(1),

    LJDW(2),

    CLIENT(3),

    SERVICEPROVIDER(4),

    CLIENTDWJLL(5),

    SAAS(6),
    ;


    private  Integer platformType;


    PlatformTypeEnum(Integer platformType) {
        this.platformType = platformType;
    }

    public Integer getPlatformType() {
        return platformType;
    }

    public void setPlatformType(Integer platformType) {
        this.platformType = platformType;
    }
}
