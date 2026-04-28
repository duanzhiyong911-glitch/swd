package com.swd.ljdw.function.pack.enums;

/**
 * <p>
 * 三方登录类型
 * </p>
 *
 * @author ch
 * @since 2023-09-14
 */
public enum ExternalAccountTypeEnum {
    /**
     * 微信
     */
    WECHAT(0, "微信"),
    /**
     * 苹果
     */
    APPLE(1, "苹果");

    private Integer type;
    private String desc;

    ExternalAccountTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
