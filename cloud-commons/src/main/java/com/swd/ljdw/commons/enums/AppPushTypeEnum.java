package com.swd.ljdw.commons.enums;

public enum AppPushTypeEnum {
    /**
     * app推送类型枚举
     */
    HELP(1,"紧急求助"),

    STARTACTIVITY1(2,"安全守护，连接你我推送消息"),

    ENDACTIVITY(3,"奖励领取通知"),

    INVITEFRIEND(4,"邀请好友成功 "),

    SHAREFRIEND(5,"亲友定位成功"),

    STARTACTIVITY2(6,"安全守护， 赞爱心得好礼"),

    FRIENDEXPIRED(7,"【亲友守护】权益过期提醒"),

    DRIVINGWEEK(8,"驾驶周报"),

    DRIVINGFUNCTION(9,"【驾驶】功能上新啦！！"),

    CIRCLE(11,"群组通知"),

    FENCE(12,"围栏通知"),

    ORDER_REMIND(15,"待支付订单提醒"),


    // v2.2.0
    FISSION(14, "裂变活动"),

    ALARM(16, "报警通知"),
    ;

    private Integer type;
    private String desc;

    AppPushTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
