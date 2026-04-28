package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备流量状态
 *
 * @author lrk
 * @date 2025/4/28
 */
@Getter
@AllArgsConstructor
public enum VideoDataStatusEnum {

    NORMAL(1, "正常", "normal"),
    ALERT(2, "预警", "alert"),
    EXHAUSTED(3, "耗尽", "exhausted");

    private final Integer type;
    private final String desc;
    private final String enDesc;

}
