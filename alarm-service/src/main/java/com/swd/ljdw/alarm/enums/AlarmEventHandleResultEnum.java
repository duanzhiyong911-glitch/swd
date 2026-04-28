package com.swd.ljdw.alarm.enums;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author lrk
 * @date 2025/5/30
 */
@Getter
@AllArgsConstructor
public enum AlarmEventHandleResultEnum {

    UNKNOWN(-1, "未知", TabelHeadersTranscodeConstant.UNKNOWN),
    PENDING(1, "未解决", TabelHeadersTranscodeConstant.UNSOLVED),
    RESOLVED(2, "已解决", TabelHeadersTranscodeConstant.SOLVED);

    private Integer type;
    private String desc;
    private Integer transCode;

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(AlarmEventHandleResultEnum.values())
                .filter(v -> Objects.equals(type, v.getType()))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }
}
