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
public enum AlarmEventHandleStatusEnum {

    UNKNOWN(-1, "未知", "Unknown", TabelHeadersTranscodeConstant.UNKNOWN),
    UNTREATED(1, "未处理", "Pending", TabelHeadersTranscodeConstant.UNPROCESSED),
    IN_PROCESS(2, "处理中", "In Progress", TabelHeadersTranscodeConstant.PROCESSING),
    RESOLVED(3, "已解决", "Resolved", TabelHeadersTranscodeConstant.SOLVED);

    private int type;
    private String desc;
    private String enDesc;
    private Integer transCode;

    public static Integer getTransCodeByHandleStatus(Integer type) {
        return Arrays.stream(AlarmEventHandleStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(AlarmEventHandleStatusEnum.UNKNOWN)
                .getTransCode();
    }

    public static String getEnDescByType(Integer type) {
        return Arrays.stream(AlarmEventHandleStatusEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(AlarmEventHandleStatusEnum.UNKNOWN)
                .getEnDesc();
    }

}
