package com.swd.ljdw.user.constant;

/**
 * 提现通道类型
 * <p>
 * 1为银行卡，2为支付宝，3为微信（暂不实现）
 */
public enum WithdrawalChannelTypeEnum {
    /**
     * 1为银行卡
     */
    BANK_CARD(1, "银行卡"),
    /**
     * 2为支付宝
     */
    ALIPAY(2, "支付宝"),
    /**
     * 3为微信
     */
    WECHAT(3, "微信");

    private Integer type;

    private String desc;

    WithdrawalChannelTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static String getDescByType(Integer type){
        for (WithdrawalChannelTypeEnum value : WithdrawalChannelTypeEnum.values()) {
            if (value.getType().equals(type)){
                return value.getDesc();
            }
        }
        return null;
    }
}
