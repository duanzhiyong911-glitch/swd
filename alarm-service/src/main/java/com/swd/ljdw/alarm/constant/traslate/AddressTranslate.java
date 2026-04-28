package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum AddressTranslate {
    /** 无法获取地址信息 */
    CAN_NOT_GET_ADDRESS("无法获取地址信息", 0);

    private final String desc;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    // TODO 翻译编码
    private final Integer transCode;

    AddressTranslate(String desc, Integer transCode) {
        this.desc = desc;
        this.transCode = transCode;
    }
}
