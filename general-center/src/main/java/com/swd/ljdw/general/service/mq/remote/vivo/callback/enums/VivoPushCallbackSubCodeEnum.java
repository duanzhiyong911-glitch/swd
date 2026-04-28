package com.swd.ljdw.general.service.mq.remote.vivo.callback.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * vivo推送回调状态码 - 子类型
 */
@Getter
public enum VivoPushCallbackSubCodeEnum {
    // 推送量级超限
    PUSH_QUOTA_LIMIT("11001", "推送量级超限"),
    // 单应用单用户频次限制
    SINGLE_USER_FREQ_LIMIT("12000", "单应用单用户频次限制"),
    // 消息过期
    MESSAGE_EXPIRE("10012", "消息过期"),
    // 在线直推时设备离线丢弃
    ONLINE_TO_OFFLINE("14002", "在线直推时设备离线丢弃"),
    // 用户未订阅
    APP_NOT_SUBSCRIBE("20001", "用户未订阅"),
    // 用户不存在
    APP_NOT_EXIST("20002", "用户不存在"),
    // 设备不活跃，即设备连续14天没有联网（包括关机状态）
    DEVICE_INACTIVE("20006", "设备不活跃"),
    ;

    private final String code;
    private final String desc;

    //减少对这些用户的无效推送。
    public static final Set<VivoPushCallbackSubCodeEnum> INVALID_PUSH_SET = new HashSet<>(Arrays.asList(ONLINE_TO_OFFLINE, SINGLE_USER_FREQ_LIMIT, APP_NOT_EXIST, DEVICE_INACTIVE));

    VivoPushCallbackSubCodeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 获取枚举对象
    public static VivoPushCallbackSubCodeEnum getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }

        for (VivoPushCallbackSubCodeEnum item : values()) {
            if (Objects.equals(item.getCode(), code)) {
                return item;
            }
        }
        //枚举对象不存在
        return null;
    }
}
