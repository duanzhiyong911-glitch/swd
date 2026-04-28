package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2025/6/9
 */
@Getter
public enum ExportEnterpriseByParentIdHeaders {
    DIRECT_SUPERVISOR(97),
    CUSTOMER_NAME(10202),
    ACCOUNT(98),
    LINK_MAN(99),
    PHONE(100),
    DEVICE_COUNT(101),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ExportEnterpriseByParentIdHeaders value : ExportEnterpriseByParentIdHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    ExportEnterpriseByParentIdHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
