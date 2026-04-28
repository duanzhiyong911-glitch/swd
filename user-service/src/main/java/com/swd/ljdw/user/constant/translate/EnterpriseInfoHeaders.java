package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/5/17
 */
@Getter
public enum EnterpriseInfoHeaders {
    IMMEDIATE_SUPERIOR(97),
    ENT_NAME(1287),
    USER_NAME(98),
    ENT_TYPE(1290),
    DEVICE_COUNT(1286),
    LINK_MAN(1289),
    PHONE(1288),
    CREATE_TIME(1285),
    STATUS(61)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        java.util.List<Integer> temp = new LinkedList<>();
        for (EnterpriseInfoHeaders value : EnterpriseInfoHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    EnterpriseInfoHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
