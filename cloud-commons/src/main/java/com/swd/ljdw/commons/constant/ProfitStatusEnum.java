package com.swd.ljdw.commons.constant;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yanzu
 * @description 分账状态枚举
 * @create 2023-11-01 16:26
 **/
@AllArgsConstructor
@NoArgsConstructor
public enum ProfitStatusEnum {

    //  冻结
    PROFIT_SHARING_DETAIL_STATUS_FREEZE(0,"冻结"),
    //  已到账
    PROFIT_SHARING_DETAIL_STATUS_SUCCESS(1,"已到账"),
    // 解冻失败
    PROFIT_SHARING_DETAIL_STATUS_FAIL(2, "冻结"),;

    private Integer profitStatus;

    private String description;

    private static final Map<Integer, String> TYPE_DESCRIPTION_MAP = new HashMap<>(20);

    static {
        for (ProfitStatusEnum profitEnum : ProfitStatusEnum.values()) {
            TYPE_DESCRIPTION_MAP.put(profitEnum.profitStatus, profitEnum.description);
        }
    }

    public static String getDescription(Integer profitStatus){
        String description = TYPE_DESCRIPTION_MAP.get(profitStatus);
        if (description != null) {
            return description;
        }
        return null;
    }

}
