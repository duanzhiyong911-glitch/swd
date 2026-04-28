package com.swd.ljdw.user.enums;

import lombok.Getter;

/**
 * 通知范围枚举类
 * @author 20438
 */
@Getter
public enum NotificationScopeEnum {

    /**
     * 所有用户
     */
    ALL_USERS(1, "所有用户"),

    /**
     * 指定用户
     */
    SPECIFIED_USERS(2, "指定用户");

    @Getter
    private final Integer type;
    private final String desc;

    NotificationScopeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    /**
     * 根据type获取枚举对象
     *
     * @param type 类型
     * @return 对应的枚举对象
     */
    public static NotificationScopeEnum fromCode(Integer type) {
        for (NotificationScopeEnum scope : NotificationScopeEnum.values()) {
            if (scope.getType().equals(type)) {
                return scope;
            }
        }
        return null;
    }
}
