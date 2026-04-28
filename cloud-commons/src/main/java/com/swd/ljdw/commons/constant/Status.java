package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Getter
public enum Status {

    /** 可用 */
    ENABLE(0, 283),
    /** 停用 */
    UNABLE(1, 284);

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (Status value : Status.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    private final Integer code;

    Status(Integer code, Integer transCode) {
        this.code = code;
        this.transCode = transCode;
    }

    public static Status getByCode(Integer code) {
        for (Status value : Status.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        throw new IllegalArgumentException();
    }
}
