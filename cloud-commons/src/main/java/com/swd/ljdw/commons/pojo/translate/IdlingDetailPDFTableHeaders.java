package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zcone
 */
@Getter
public enum IdlingDetailPDFTableHeaders {
    /** 从 */
    FROM(295),
    /** 到 */
    TO(296),
    /** 停留时间 */
    STATIC_TIME(28),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (IdlingDetailPDFTableHeaders value : IdlingDetailPDFTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    IdlingDetailPDFTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
