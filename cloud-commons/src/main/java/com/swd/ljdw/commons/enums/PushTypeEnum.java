package com.swd.ljdw.commons.enums;

import lombok.Getter;

@Getter
public enum PushTypeEnum {
    /**
     *
     */
    JI_GUANG(0, PushSystemTypeConstant.DEFAULT, "默认极光推送", "jiguang"),

    APNS_IOS(1, PushSystemTypeConstant.IOS, "apns ios推送", "apns"),

    FCM_ANDROID(2, PushSystemTypeConstant.ANDROID, "fcm安卓推送", "fcm"),

    HUAWEI(3, PushSystemTypeConstant.ANDROID, "华为推送", "huawei"),

    XIAOMI(4, PushSystemTypeConstant.ANDROID, "小米推送", "xiaomi"),

    HONOR(5, PushSystemTypeConstant.ANDROID, "荣耀推送", "honor"),

    OPPO(6, PushSystemTypeConstant.ANDROID, "OPPO推送", "oppo"),

    VIVO(7, PushSystemTypeConstant.ANDROID, "VIVO推送", "vivo"),
    ;

    public final Integer id;
    private final Integer systemType;
    private final String desc;
    private final String name;

    /**
     * @param id
     * @param systemType 系统类型
     * @param desc       描述
     */
    PushTypeEnum(Integer id, Integer systemType, String desc, String name) {
        this.id = id;
        this.systemType = systemType;
        this.desc = desc;
        this.name = name;
    }
}
