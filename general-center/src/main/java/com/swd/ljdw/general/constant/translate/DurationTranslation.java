package com.swd.ljdw.general.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum DurationTranslation {
    /** 天 */
    DAY(40),
    /** 时 */
    HOUR(41),
    /** 分 */
    MINUTE(42),
    /** 秒 */
    SECOND(43)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DurationTranslation value : DurationTranslation.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    // TODO 翻译编码
    private final Integer transCode;

    DurationTranslation(Integer transCode) {
        this.transCode = transCode;
    }
}
