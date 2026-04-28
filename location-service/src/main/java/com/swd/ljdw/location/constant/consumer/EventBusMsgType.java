package com.swd.ljdw.location.constant.consumer;

/**
 * 事件消息类型
 * @author LSY
 * @since 2022/6/7
 */
public enum EventBusMsgType {
    /** 定位 */
    LOCATION("location"),
    /** 告警 */
    ALARM("alarm"),
    /** 车辆信息 */
    CAR_INFO("carInfo");

    private final String type;

    public String getType() {
        return type;
    }

    EventBusMsgType(String type) {
        this.type = type;
    }
}
