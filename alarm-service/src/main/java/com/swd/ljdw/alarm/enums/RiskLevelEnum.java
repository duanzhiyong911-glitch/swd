package com.swd.ljdw.alarm.enums;


import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author lrk
 * @date 2025/03/14
 */
@Getter
@AllArgsConstructor
public enum RiskLevelEnum {

    UNKNOWN(-1, "未知", "unknown", TabelHeadersTranscodeConstant.UNKNOWN),
    LOW_RISK(1, "低风险", "Low risk", TabelHeadersTranscodeConstant.LOW_RISK),
    MEDIUM_RISK(2, "中风险", "Medium risk", TabelHeadersTranscodeConstant.MEDIUM_RISK),
    HIGH_RISK(3, "高风险", "High risk", TabelHeadersTranscodeConstant.HIGH_RISK);

    private int type;
    private String desc;
    private String enDesc;
    private Integer transCode;

    public static Integer getTransCodeByConfigLevel(Integer type) {
        return Arrays.stream(RiskLevelEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(RiskLevelEnum.UNKNOWN)
                .getTransCode();
    }

    public static String getDescByType(Integer type) {
        return Arrays.stream(RiskLevelEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(RiskLevelEnum.UNKNOWN)
                .getDesc();
    }

    public static String getEnDescByType(Integer type) {
        return Arrays.stream(RiskLevelEnum.values())
                .filter(v -> Objects.equals(v.getType(), type))
                .findFirst()
                .orElse(RiskLevelEnum.UNKNOWN)
                .getEnDesc();
    }

}
