package com.swd.ljdw.commons.enums;

import cn.hutool.core.collection.CollUtil;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
public enum PushStatusEnum {
    /**
     * 状态（0：待发送，1：推送中，2：推送成功，3：推送失败）
     */
    PENDING(0, "待发送"),
    SENDING(1, "推送中"), //这个可能没有实际意义，回执部分看PushArriveEnum
    SUCCESS(2, "推送成功"),
    FAIL(3, "推送失败");
    private final int code;
    private final String desc;

    PushStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static PushStatusEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (PushStatusEnum pushStatus : values()) {
            if (pushStatus.getCode() == code) {
                return pushStatus;
            }
        }
        return null;
    }

    /**
     * 获取对应ID
     */
    public static List<Integer> getIdsByEnumList(List<PushStatusEnum> pushStatusEnumList) {
        if (CollUtil.isEmpty(pushStatusEnumList)) {
            return null;
        }

        List<Integer> availableIds = new ArrayList<>(10);
        for (PushStatusEnum pushStatusEnum : pushStatusEnumList) {
            availableIds.add(pushStatusEnum.getCode());
        }
        return availableIds;
    }
}
