package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备流量明细类型
 *
 * @author lrk
 * @date 2025/4/28
 */
@Getter
@AllArgsConstructor
public enum VideoDataDetailTypeEnum {

    UNKNOWN(-1, "未知", "unknown"),
    RECHARGE(1, "充值", "recharge"),
    RECYCLE(2, "回收", "recycle"),
    CONSUMPTION(3, "消耗", "consumption");

    private final int type;
    private final String desc;
    private final String enDesc;

}
