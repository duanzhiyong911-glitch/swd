package com.swd.ljdw.function.pack.enums;


import cn.hutool.core.text.CharSequenceUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付方式类型枚举
 * @author zhangqin
 * @Date 2023/09/05
 */
public enum PayTypeEnum {
    // 微信
    WECHAT(1, "微信"),
    // 支付宝
    ALIPAY(2, "支付宝"),
    // Stripe国际支付
    STRIPE(3, "Stripe国际支付"),
    // 立即定位平台账号
    LJDW_ACCOUNT(4, "账户");


    private final int type;
    private final String description;

    private static final Map<Integer, String> TYPE_DESCRIPTION_MAP = new HashMap<>(20);

    PayTypeEnum(int type, String description) {
        this.type = type;
        this.description = description;
    }

    static {
        for (PayTypeEnum payTypeEnum : PayTypeEnum.values()) {
            TYPE_DESCRIPTION_MAP.put(payTypeEnum.type, payTypeEnum.description);
        }
    }

    public int getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public static String getDescriptionByType(int type) {
        String description = TYPE_DESCRIPTION_MAP.get(type);
        if (CharSequenceUtil.isNotBlank(description)){
            return description;
        }
        return null;
    }
}
