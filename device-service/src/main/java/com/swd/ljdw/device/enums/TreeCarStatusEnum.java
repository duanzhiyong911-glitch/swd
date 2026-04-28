package com.swd.ljdw.device.enums;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/8/25 16:56
 */
public enum TreeCarStatusEnum {

    ONLINE(1, "在线"),
    UN_ONLINE(0, "未在线"),
    STATUS(1, "激活"),
    UN_STATUS(0, "未激活"),
    ON_SERVICE_STATE(0,  "未过期"),
    UN_SERVICE_STATE(1, "已过期");
    private Integer code;
    private String name;

    TreeCarStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }


    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
