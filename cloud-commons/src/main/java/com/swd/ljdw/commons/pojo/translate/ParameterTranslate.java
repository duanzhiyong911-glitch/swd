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
public enum ParameterTranslate {
    /** 默认分组 */
    DEFAULT_GROUP(85),
    /** 我的客户 */
    MY_CLIENT(86),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ParameterTranslate value : ParameterTranslate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    private final Integer transCode;

    ParameterTranslate(Integer transCode) {
        this.transCode = transCode;
    }

}
