package com.swd.ljdw.user.enums;

/**
 * 服务商分账配置类型
 * @author LiuYadai 2023年1月29日15:52:47
 */
@Deprecated
public enum ProfitSharingConfigTypeEnum {

    SWD(0),

    NORMAL(1);

    private Integer type;

    ProfitSharingConfigTypeEnum(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }
}
