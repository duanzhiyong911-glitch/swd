package com.swd.ljdw.user.enums;

import lombok.Getter;

/**
 * 公告通知规则类型枚举
 */
@Getter
public enum NotificationRulesEnum {
    
    /**
     * 仅通知一次
     */
    ONLY_ONCE(1, "仅通知一次"),
    
    /**
     * 重复通知，不支持选择不再提示
     */
    REPEAT_WITHOUT_SUPPRESS(2, "重复通知，不支持选择不再提示"),
    
    /**
     * 重复通知，支持选择不再提示
     */
    REPEAT_WITH_SUPPRESS(3, "重复通知，支持选择不再提示"),
    
    /**
     * 重复通知，强制查看后不再提示
     */
    REPEAT_WITH_FORCE_VIEW(4, "重复通知，强制查看后不再提示");
    
    private final Integer type;
    private final String desc;
    
    NotificationRulesEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    /**
     * 根据type获取枚举实例
     * @param type 类型编码
     * @return 对应的枚举实例，找不到返回null
     */
    public static NotificationRulesEnum fromType(Integer type) {
        for (NotificationRulesEnum rule : values()) {
            if (rule.type.equals(type)) {
                return rule;
            }
        }
        return null;
    }
}
