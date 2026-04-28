package com.swd.ljdw.device.constant.translate;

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
public enum AccStatusTranslate {
    /** acc开（打火） */
    ACC_ON(58),
    /** acc关（熄火） */
    ACC_OFF(59)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (AccStatusTranslate value : AccStatusTranslate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    AccStatusTranslate(Integer transCode) {
        this.transCode = transCode;
    }
}
