package com.swd.ljdw.general.service.mq.remote.vivo.callback.enums;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * vivo推送回调状态码
 */
@Getter
public enum VivoPushCallbackCodeEnum {
    /**
     * 到达
     */
    ARRIVE("0", "到达"),
    /**
     * 管控
     */
    CONTROLLED("100", "管控"),
    /**
     * 消息审核不通过
     */
    MESSAGE_NOT_PASS("101", "消息审核不通过"),
    /**
     * 不匹配
     */
    NO_MATCH("102", "不匹配"),
    /**
     * 离线消息被覆盖
     */
    OFFLINE_OVERWRITE("103", "离线消息被覆盖"),
    /**
     * 未展示
     */
    UNSHOW("104", "未展示"),
    ;

    private final String code;
    private final String desc;

    //减少对这些用户的无效推送。
    public static final Set<VivoPushCallbackCodeEnum> INVALID_PUSH_SET = new HashSet<>(Arrays.asList(CONTROLLED, NO_MATCH));

    VivoPushCallbackCodeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    // 获取枚举对象
    public static VivoPushCallbackCodeEnum getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }

        for (VivoPushCallbackCodeEnum item : values()) {
            if (Objects.equals(item.getCode(), code)) {
                return item;
            }
        }
        //枚举对象不存在
        return null;
    }
}
