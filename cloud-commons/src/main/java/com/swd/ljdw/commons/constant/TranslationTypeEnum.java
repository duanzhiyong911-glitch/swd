package com.swd.ljdw.commons.constant;

import lombok.Getter;

/**
 * @author LSY
 * @since 2023/9/15
 */
@Getter
public enum TranslationTypeEnum {
    /** 请求返回错误文本国际化 */
    ERROR("err"),
    /** 指令文本国际化 */
    COMMAND("cmd"),
    /** 导出报表表头文本国际化 */
    EXPORT("exp"),
    /** 报警类型文本国际化 */
    ALARM("alm"),
    /** 推送邮件国际化 */
    EMAIL_PUSH("ema"),
    /** app推送内容国际化 */
    APP_PUSH("psh"),
    /** 字典国际化 */
    DICT("dic"),
    /** 其他杂项国际化 */
    OTHER("oth")
    ;

    private final String type;

    TranslationTypeEnum(String type) {
        this.type = type;
    }
}
