package com.swd.ljdw.general.service.mq.remote.oppo.callback.enums;

import lombok.Getter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * OPPO推送回调状态码
 */
@Getter
public enum OppoPushCallbackCodeEnum {
    PUSH_ARRIVE("push_arrive", "推送到达"),
    REGID_INVALID("regid_invalid", "regid无效"),
    USER_DAILY_LIMIT("user_daily_limit", "用户今日推送限制"),
    ;

    private final String event;
    private final String desc;

    //减少无效推送
    public static final Set<OppoPushCallbackCodeEnum> INVALID_PUSH_SET = new HashSet<>(Collections.singletonList(REGID_INVALID));

    OppoPushCallbackCodeEnum(String event, String desc) {
        this.event = event;
        this.desc = desc;
    }

    // 获取枚举对象
    public static OppoPushCallbackCodeEnum getByCode(String event) {
        for (OppoPushCallbackCodeEnum item : values()) {
            if (item.getEvent().equals(event)) {
                return item;
            }
        }
        //枚举对象不存在
        return null;
    }
}
