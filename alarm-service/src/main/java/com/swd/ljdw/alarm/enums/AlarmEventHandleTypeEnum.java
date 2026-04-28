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
public enum AlarmEventHandleTypeEnum {

    UNKNOWN(-1, "未知", "Unknown", TabelHeadersTranscodeConstant.UNKNOWN),
    PHONE(1, "电话通知", "Phone notification", TabelHeadersTranscodeConstant.PHONE_NOTIFICATION),
    WECHAT(2, "微信通知", "WeChat notification", TabelHeadersTranscodeConstant.WECHAT_NOTIFICATION),
    MISTAKE(3, "误报", "False Report", TabelHeadersTranscodeConstant.FALSE_REPORT),
    OTHER(4, "其他", "Other", TabelHeadersTranscodeConstant.OTHER);

    private final Integer type;
    private final String desc;
    private final String enDesc;
    private final Integer transCode;

    public static Integer getTransCodeByType(Integer type) {
        return Arrays.stream(AlarmEventHandleTypeEnum.values())
                .filter(v -> Objects.equals(type, v.getType()))
                .findFirst()
                .orElse(UNKNOWN)
                .getTransCode();
    }

}
