package com.swd.ljdw.user.constant;

/**
 * 提现类型
 * 类型（1企业账号提现，2个人账号提现）
 */
public enum WithdrawalTypeEnum {
    // 企业提现
    ENTERPRISE_WITHDRAWAL(1, "企业账号"),
    // 个人提现
    PERSONAL_WITHDRAWAL(2, "个人账号");

    private Integer type;

    private String desc;

    public static String getDescByType(Integer type){
        for (WithdrawalTypeEnum value : WithdrawalTypeEnum.values()) {
            if (value.getType().equals(type)){
                return value.getDesc();
            }
        }
        return null;
    }

    WithdrawalTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}

