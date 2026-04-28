package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/4/2
 */
@Getter
public enum ExpiredEnum {
    /** 已失效 */
    EXPIRED(170),
    /** 未失效 */
    NOT_EXPIRED(172)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ExpiredEnum value : ExpiredEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    // TODO 翻译编码
    private final Integer transCode;

    ExpiredEnum(Integer transCode) {
        this.transCode = transCode;
    }
}
