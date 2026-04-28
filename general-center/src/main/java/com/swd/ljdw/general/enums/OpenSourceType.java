package com.swd.ljdw.general.enums;

/**
 * 开放资源服务的类型
 * @author LiuYadai 2022年12月20日16:50:11
 */
public enum OpenSourceType {

    /**
     * 免登录
     */
    AUTO_LOGIN(1)

    ;

    private Integer type;

    OpenSourceType(Integer type) {
        this.type = type;
    }

    public Integer getType() {
        return type;
    }

}
