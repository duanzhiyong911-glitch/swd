package com.swd.ljdw.device.constant;

import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/11/27
 */
@Getter
public enum OrderType {
    /** 查询指令 */
    QUERY(0),
    /** 设置指令 */
    SET(1),
    /** 更多指令 */
    MORE(2),
    /** 录音指令 */
    VOICE(3),
    /**
     * 蓝牙绑定
     */
    BLUETOOTH(998),
    SUBTAG(999);

    public static final List<Integer> NORMAL_ORDER_VALUE_LIST = Arrays.asList(QUERY.getValue(), SET.getValue(), MORE.getValue(), BLUETOOTH.getValue(), SUBTAG.getValue());
    public static final List<Integer> VOICE_ORDER_VALUE_LIST = Collections.singletonList(VOICE.getValue());

    private final int value;
    OrderType(Integer value) {
        this.value = value;
    }

    public static OrderType getByOrderType(Integer orderType) {
        for (OrderType value : OrderType.values()) {
            if (Objects.equals(value.getValue(), orderType)) {
                return value;
            }
        }
        return null;
    }
}
