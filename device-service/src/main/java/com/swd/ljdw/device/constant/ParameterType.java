package com.swd.ljdw.device.constant;

import lombok.Getter;

/**
 * @author LSY
 * @since 2023/11/24
 */
@Getter
public enum ParameterType {
    /**
     * 0:下拉选择
     * 1:开关
     * 2:数值
     * 3:时长
     * 4:文本
     * 5:文本数组
     * 6:时间选择
     * 7:时间选择数组
     * 8:纯展示文本
     * 9:多选
     * 10:密码
     * 11:隐藏值
     * 12:时间段
     * 13:单选
     * 14:日期限制
     */
    SELECT(0),
    SWITCH(1),
    NUMBER(2),
    INTERVAL(3),
    TEXT(4),
    TEXT_ARRAY(5),
    TIME(6),
    TIME_ARRAY(7),
    DISPLAY_TEXT(8),
    CHECKBOX(9),
    PASSWORD(10),
    HIDDEN(11),
    DURATION(12),
    RADIO(13),
    PERIOD(14);

    private final int code;

    ParameterType(int code) {
        this.code = code;
    }
}
