package com.swd.ljdw.general.service.mq.remote.huawei.callback.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 推送回调状态码
 */
@Getter
public enum PushCallbackCodeEnum {
    SUCCESS(0, "成功送达"),
    APP_NOT_INSTALLED(2, "应用未安装"),
    TOKEN_NOT_EXIST(5, "指定的Token在当前Android终端用户下不存在"),
    NOTIFICATION_BAR_MESSAGE_NOT_SHOW(6, "通知栏消息不展示"),
    DEVICE_INACTIVE(10, "非活跃设备"),
    OTHER_ERROR(14, "其它错误"),
    OFFLINE_USER(15, "离线用户消息管控"),
    USER_ID_NOT_MATCH(22, "userID不匹配"),
    APP_PROCESS_NOT_EXIST(27, "应用进程不存在"),
    SYSTEM_VERSION_OR_APP_NOT_SUPPORT(31, "系统版本或应用不支持该消息"),
    DEVICE_UNLOCKED(51, "终端设备处于开机未解锁状态"),
    SEND_LIMIT(102, "消息频控丢弃"),
    PROFILE_ID_NOT_EXIST(144, "profileId不存在"),
    SEND_CONTROL(201, "消息发送管控"),
    MESSAGE_FREQUENCY(256, "资讯营销类消息频次限制"),
    ;


    private final Integer code;
    private final String desc;

    //您需要对上述状态中的2、5、6、10、201做过滤处理，减少对这些用户的无效推送。
    public static final Set<PushCallbackCodeEnum> INVALID_PUSH_SET = new HashSet<>(Arrays.asList(
            APP_NOT_INSTALLED, TOKEN_NOT_EXIST, NOTIFICATION_BAR_MESSAGE_NOT_SHOW, DEVICE_INACTIVE, SEND_CONTROL
    ));

    PushCallbackCodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 获取枚举对象
    public static PushCallbackCodeEnum getByCode(int code) {
        for (PushCallbackCodeEnum item : values()) {
            if (item.getCode() == code) {
                return item;
            }
        }
        //枚举对象不存在
        return null;
    }
}
