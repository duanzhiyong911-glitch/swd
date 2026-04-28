package com.swd.ljdw.user.enums;

/**
 * 账户类型枚举：1冻结，2可用
 * @author LiuYadai 2023年1月31日15:19:31
 */
@Deprecated
public enum AccountTypeEnum {

    /**
     * 冻结账户
     * */
    ACCOUNT_TYPE_FREEZE(1),
    /**
     * 可用账户
     * */
    ACCOUNT_TYPE_AVAILABLE(2);

    private Integer accountType;

    AccountTypeEnum(Integer accountType) {
        this.accountType = accountType;
    }

    public Integer getAccountType() {
        return accountType;
    }

    public void setAccountType(Integer accountType) {
        this.accountType = accountType;
    }
}
