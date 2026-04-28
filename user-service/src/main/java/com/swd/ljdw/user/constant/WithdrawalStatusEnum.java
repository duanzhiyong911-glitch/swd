package com.swd.ljdw.user.constant;

import java.util.HashMap;

/**
 * 提现状态枚举
 */
public enum WithdrawalStatusEnum {
    /**
     * 0提现中
     * */
    WITHDRAWING(0, "提现中"),
    /**
     * 1提现成功
     * */
    SUCCESSFUL_WITHDRAWAL(1, "提现成功"),

    /**
     * 2提现失败
     * */
    WITHDRAWAL_FAILURE(2, "提现失败"),
    /**
     * 3退汇
     * */
    RETURN_REMITTANCE(3, "退汇");

    private Integer status;

    private String description;

    private static HashMap<Integer, String> map = new HashMap<>(4);

    static {
        for (WithdrawalStatusEnum value : WithdrawalStatusEnum.values()) {
            map.put(value.getStatus(), value.getDescription());
        }
    }


    WithdrawalStatusEnum(Integer status) {
        this.status = status;
    }

    WithdrawalStatusEnum(Integer status, String description) {
        this.status = status;
        this.description = description;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public static String getDescByStatus(Integer status){
        if (null == status){
            return null;
        }
        return map.get(status);
    }
}
