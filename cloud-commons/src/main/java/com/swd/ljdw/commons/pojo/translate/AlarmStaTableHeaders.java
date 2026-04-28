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
public enum AlarmStaTableHeaders {
    /** 日期 */
    DATE(TabelHeadersTranscodeConstant.DATE)

    ;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (AlarmStaTableHeaders value : AlarmStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    AlarmStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
