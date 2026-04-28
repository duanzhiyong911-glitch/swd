package com.swd.ljdw.commons.enums;

import lombok.Getter;

import java.util.Objects;

@Getter
public enum PushArriveEnum {
    /**
     * 消息送达状态（0：无状态，1：已送达，2：未送达）
     */
    ARRIVED(0, "无状态"),
    DELIVERED(1, "已送达"),
    UNDELIVERED(2, "未送达");
    private final int code;
    private final String desc;

    PushArriveEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PushArriveEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return PushArriveEnum.ARRIVED;
        }
        for (PushArriveEnum pushArriveEnum : PushArriveEnum.values()) {
            if (pushArriveEnum.getCode() == code) {
                return pushArriveEnum;
            }
        }
        return PushArriveEnum.ARRIVED;
    }
}
