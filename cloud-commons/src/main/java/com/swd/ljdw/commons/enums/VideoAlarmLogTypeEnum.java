package com.swd.ljdw.commons.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 日志类型枚举
 */
@Getter
@AllArgsConstructor
public enum VideoAlarmLogTypeEnum {

    GENERATE_EVENT(1, "生成事件"),
    REALTIME_MONITOR(2, "实时监控"),
    DEVICE_LISTEN(3, "设备监听"),
    DEVICE_INTERCOM(4, "设备对讲"),
    TERMINAL_BROADCAST(5, "终端读播"),
    HANDLE_EVENT(6, "处理事件");

    private final int code;
    private final String description;

    public static VideoAlarmLogTypeEnum getByCode(Integer code) {
        return Arrays.stream(values())
                .filter(e -> e.code == code)
                .findFirst()
                .orElse(null);
    }

}
