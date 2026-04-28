package com.swd.ljdw.multimedia.enums;


public enum TR11SessionPackInfoEnum {
    START_THE_PACKAGE(0, "开始包"),
    MIDDLE_PACKAGE(1, "中间包"),
    END_THE_PACKAGE(2, "结束包"),
    SINGLE_PACKAGE(3, "单次包（1分钟合包）"),
    EMPTY_END_PACKAGE(4, "空包结束包"),
    ;
    private Integer type;
    private String desc;

    TR11SessionPackInfoEnum(Integer type, String desc) {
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
