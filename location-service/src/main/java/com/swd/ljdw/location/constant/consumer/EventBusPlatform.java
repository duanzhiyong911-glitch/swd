package com.swd.ljdw.location.constant.consumer;

/**
 * @author LSY
 * @since 2022/6/7
 */
public enum EventBusPlatform {
    /** 所有平台，不指定平台 */
    ALL("all"),
    /** 汽车金融 */
    CAR_FINANCE("carFinance");

    private final String platform;

    public String getPlatform() {
        return platform;
    }

    EventBusPlatform(String platform) {
        this.platform = platform;
    }
}
