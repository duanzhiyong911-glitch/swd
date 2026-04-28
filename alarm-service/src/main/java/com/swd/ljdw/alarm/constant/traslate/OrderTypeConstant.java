package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

/**
 * @author LSY
 * @since 2023/10/23
 */
@Getter
public enum OrderTypeConstant {
    /** 查询指令 */
    QUERY("0", 60650),
    /** 设置指令 */
    SETTING("1", 60601),
    /** 控制指令 */
    CONTROLLER("2", 70235),
    /** 录音指令 */
    VOICE("3", 70065),
    /** 录音信息 */
    VOICE_MESSAGE("3", 70234),
    ;

    private final String title;
    // TODO 翻译编码
    private final Integer transCode;

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.COMMAND;

    OrderTypeConstant(String title, Integer transCode) {
        this.title = title;
        this.transCode = transCode;
    }
}
