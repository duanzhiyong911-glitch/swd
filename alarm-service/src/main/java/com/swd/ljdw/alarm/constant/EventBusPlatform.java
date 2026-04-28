package com.swd.ljdw.alarm.constant;

/**
 * @author LSY
 * @since 2022/6/7
 */
public enum EventBusPlatform {
    /** 所有平台，不指定平台 */
    ALL("all"),
    /** 汽车金融 */
    CAR_FINANCE("carFinance"),
    /** 对外开放资源 */
    OPEN_SOURCE("openSource");

    private final String platform;

    public String getPlatform() {
        return platform;
    }

    EventBusPlatform(String platform) {
        this.platform = platform;
    }
}
