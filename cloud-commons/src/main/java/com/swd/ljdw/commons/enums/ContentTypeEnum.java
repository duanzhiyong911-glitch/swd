package com.swd.ljdw.commons.enums;

import lombok.Getter;

/**
 * 内容类型枚举类
 */
@Getter
public enum ContentTypeEnum {
    /*
        application/x-www-form-urlencoded
        application/json
     */
    APPLICATION_FORM_URLENCODED("application/x-www-form-urlencoded"),
    APPLICATION_JSON("application/json");

    private final String contentType;


    ContentTypeEnum(String contentType) {
        this.contentType = contentType;
    }
}
