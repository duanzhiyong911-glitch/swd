package com.swd.ljdw.user.enums;

/**
 * 账户收入类型：0-收入，1-支出
 * @author LiuYadai 2023年1月31日15:39:05
 */
@Deprecated
public enum AccountInOutTypeEnum {

    IN(0),

    OUT(1),

    ;

    private Integer inOutType;

    AccountInOutTypeEnum(Integer inOutType) {
        this.inOutType = inOutType;
    }

    public Integer getInOutType() {
        return inOutType;
    }

    public void setInOutType(Integer inOutType) {
        this.inOutType = inOutType;
    }
}
