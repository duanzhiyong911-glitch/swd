package com.swd.ljdw.general.service.mq.remote.honor.callback.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 荣耀推送回调状态码
 */
@Getter
public enum HonorPushCallbackCodeEnum {
    SUCCESSFUL_DELIVERY_TO_PROCESS(40000001, "透传消息已成功下发给目标应用进程"),
    NOTIFICATION_ARRIVED(40000002, "通知栏消息到达终端设备"),
    APP_NOT_FOUND(40000003, "目标应用不存在（未安装）"),
    INVALID_TOKEN(40000004, "指定的Token在终端用户下失效或不存在"),
    NOTIFICATION_PERMISSION_DENIED(40000005, "目标应用通知栏开关被关闭，无通知栏展示权限"),
    APP_DISABLED(40000006, "目标应用在终端设备被禁用或停用"),
    NOTIFICATION_CLICKED(40000007, "通知栏消息被点击"),
    MESSAGE_DISCARDED_SYSTEM_REASONS(40000009, "消息因系统原因丢弃，展示失败。主要的原因可能是消息发送数量超过《消息数量管理细则》配额"),
    FAILED_TO_OPEN_APP_PAGE(40000011, "通知栏跳转目标应用页面失败。一般由于指定的目标页面不存在或者无权限打开该页面"),
    CONTROLLED_NOTIFICATION(40000013, "通知消息被管控，表示手机处于息屏状态一段时间后，系统对电量优化的一种管控状态，当手机再次亮屏后，会重新下发消息"),
    USER_MISMATCH(40000014, "token指定的用户与终端设备当前用户不匹配"),
    NOTIFICATION_DISPLAY_FAILED(40000015, "通知栏展示失败，消息丢弃。（需检查Intent是否有效）"),
    APP_PROCESS_NOT_FOUND(50000003, "在终端设备上目标应用进程不存在导致透传消息被缓存");
    ;


    private final Integer code;
    private final String desc;

    //减少无效推送,参考华为策略
    public static final Set<HonorPushCallbackCodeEnum> INVALID_PUSH_SET = new HashSet<>(Arrays.asList(
            APP_NOT_FOUND, INVALID_TOKEN, NOTIFICATION_PERMISSION_DENIED, CONTROLLED_NOTIFICATION
    ));

    HonorPushCallbackCodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 获取枚举对象
    public static HonorPushCallbackCodeEnum getByCode(int code) {
        for (HonorPushCallbackCodeEnum item : values()) {
            if (item.getCode() == code) {
                return item;
            }
        }
        //枚举对象不存在
        return null;
    }
}
