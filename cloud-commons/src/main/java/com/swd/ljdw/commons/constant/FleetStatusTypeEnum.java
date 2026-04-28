package com.swd.ljdw.commons.constant;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public enum FleetStatusTypeEnum {
    /**
     * 全部：0，运动：1，静止：2，超速：3，怠速：4，离线：5，到期：6，未激活：7
     */
    DEFAULT(0, "全部"),
    RUNNING(1, "运动"),
    STATIC(2, "静止"),
    OVER_SPEED(3, "超速"),
    IDLING(4, "怠速"),
    OFF_LINE(5, "离线"),
    EXPIRE(6, "到期"),
    NOT_ACTIVATED(7, "未激活");
    private Integer statusType;
    private String desc;

    FleetStatusTypeEnum(Integer statusType, String desc) {
        this.statusType = statusType;
        this.desc = desc;
    }

    public Integer getStatusType() {
        return statusType;
    }

    public String getDesc() {
        return desc;
    }

    public static final List<Integer> SPEED_ZERO_STATUS_LIST = new ArrayList<>(Arrays.asList(STATIC.getStatusType(), OFF_LINE.getStatusType(), EXPIRE.getStatusType(), NOT_ACTIVATED.getStatusType()));


    public static final List<Integer> MILEAGE_ZERO_STATUS_LIST = new ArrayList<>(Arrays.asList(OFF_LINE.getStatusType(), EXPIRE.getStatusType(), NOT_ACTIVATED.getStatusType()));
}
