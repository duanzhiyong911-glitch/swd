package com.swd.ljdw.general.feign.forest.helpCenter.enums;

import lombok.Getter;

/**
 * @author xJh
 * @since  2026/1/21
 * 帮助中心错误码 枚举
 **/
@Getter
public enum ErrorCode {

    // 业务类错误
    ARTICLE_NOT_EXIST(10319,"C06008", "77788", "内容已下架"),


    //未知错误
    NO_KNOW(-1, "C06009","77789", "未知错误");


    //帮助中心错误码
    private final Integer code;
    //sas错误码
    private final String codeSaaS;
    //翻译编码
    private final String transCode;
    //描述
    private final String description;

    ErrorCode(Integer code,String codeSaaS, String transCode, String description) {
        this.code = code;
        this.codeSaaS = codeSaaS;
        this.transCode = transCode;
        this.description = description;
    }

    /**
     * 根据 code 获取对应的枚举对象
     */
    public static ErrorCode getByCode(Integer code) {
        for (ErrorCode errorCode : values()) {
            if (errorCode.code.equals(code)) {
                return errorCode;
            }
        }
        return NO_KNOW;
    }
}
