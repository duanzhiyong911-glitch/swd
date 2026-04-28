package com.swd.ljdw.general.constant;


import lombok.Getter;

/**
 * AppPushType 枚举类用于表示不同类型的app推送方式。
 * 该枚举类定义了多种推送方式，包括iOS、Android、华为、小米、荣耀、OPPO和vivo。
 * 每种推送方式都有一个对应的整型值和描述信息。
 * <p>
 * 构造函数参数：
 * - pushType: 推送方式的整型值。
 * - desc: 推送方式的描述信息。
 * <p>
 * 示例：
 * AppPushType iosPushType = AppPushType.IOS;
 * System.out.println(iosPushType.getDesc()); // 输出: ios app推送
 * <p>
 * 注意：
 * 该枚举类主要用于标识不同的推送方式，不包含具体的推送逻辑。
 */
@Getter
public enum AppPushType {
    IOS(0, "ios app推送"),
    ANDROID(1, "安卓 app推送"),
    HUAWEI(2, "华为 app推送"),
    XIAOMI(3, "小米 app推送"),
    HONOR(4, "荣耀 app推送"),
    POPPO(5, "oppo app推送"),
    VIVO(6, "vivo app推送");

    private Integer pushType;

    private String desc;

    AppPushType(Integer pushType, String desc) {

        this.pushType = pushType;
        this.desc = desc;
    }
}
