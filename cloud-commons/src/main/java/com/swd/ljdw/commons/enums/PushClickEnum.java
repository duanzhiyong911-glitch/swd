package com.swd.ljdw.commons.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum PushClickEnum {
    /**
     * 点击状态（0：未点击，1：已点击）
     */
    CLICK_STATUS(0, "未点击"),
    /**
     * 点击状态（0：未点击，1：已点击）
     */
    CLICK_STATUS_YES(1, "已点击");
    private final Integer code;
    private final String desc;

    PushClickEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PushClickEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (PushClickEnum pushClickEnum : values()) {
            if (Objects.equals(pushClickEnum.getCode(), code)) {
                return pushClickEnum;
            }
        }
        return null;
    }
}
