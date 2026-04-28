package com.swd.ljdw.general.service.mq.remote.xiaomi.callback.enums;

import lombok.Getter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 小米推送回调状态码
 */
@Getter
public enum XiaomiPushCallbackCodeEnum {
    // 送达
    DELIVERED(1, "消息已送达"),
    // 点击
    CLICKED(2, "消息被用户点击"),
    // 无法找到目标设备
    APP_NOT_INSTALLED(16, "无法找到目标设备"),
    // 客户端调用了disablePush接口禁用Push
    DEVICE_INACTIVE(32, "客户端调用了disablePush接口禁用Push"),
    // 目标设备不符合过滤条件
    TOKEN_NOT_EXIST(64, "目标设备不符合过滤条件"),
    // 单日推送总量超限或单设备接收超限
    SEND_CONTROL(128, "单日推送总量超限或单设备接收超限"),
    // 消息有效期TTL过期
    NOTIFICATION_BAR_MESSAGE_NOT_SHOW(1024, "消息有效期TTL过期");
    ;

    private final Integer code;
    private final String desc;

    //建议针对上述状态中的16类型做过滤处理，减少对这些用户的无效推送。
    public static final Set<XiaomiPushCallbackCodeEnum> INVALID_PUSH_SET = new HashSet<>(Collections.singletonList(APP_NOT_INSTALLED));

    XiaomiPushCallbackCodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 获取枚举对象
    public static XiaomiPushCallbackCodeEnum getByCode(int code) {
        for (XiaomiPushCallbackCodeEnum item : values()) {
            if (item.getCode() == code) {
                return item;
            }
        }
        //枚举对象不存在
        return null;
    }
}
