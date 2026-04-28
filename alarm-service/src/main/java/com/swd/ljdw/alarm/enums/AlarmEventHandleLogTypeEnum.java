package com.swd.ljdw.alarm.enums;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author lrk
 * @date 2025/3/20
 */
@Getter
@AllArgsConstructor
public enum AlarmEventHandleLogTypeEnum {

    UNKNOWN(-1, "未知", TabelHeadersTranscodeConstant.UNKNOWN, null),
    GENERATE_EVENT(1, "生成事件", TabelHeadersTranscodeConstant.GENERATE_EVENT, "generateEventLogConvertService"),
    ONLINE_MONITOR(2, "实时监控", 0, null),
    DEVICE_MONITOR(3, "设备监听", 0, null),
    DEVICE_TALK(4, "设备对讲", 0, null),
    TERMINAL_TALK(5, "终端读播", 0, null),
    HANDLE(6, "处理", TabelHeadersTranscodeConstant.DEAL_WITH, "handleLogConvertService");

    private final int type;
    private final String desc;
    private final Integer transCode;
    private final String convertService;

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(AlarmEventHandleLogTypeEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(AlarmEventHandleLogTypeEnum.UNKNOWN)
                .getTransCode();
    }

    public static String getConvertServiceByType(Integer type) {
        return Arrays.stream(AlarmEventHandleLogTypeEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(AlarmEventHandleLogTypeEnum.UNKNOWN)
                .getConvertService();
    }

}
