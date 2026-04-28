package com.swd.ljdw.user.constant;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Getter
public enum PointCardLogTypeEnum {
    /** 支出 */
    SPENDING(0, 109),
    /** 收入 */
    INCOMER(1, 110),
    ;

    public static final List<Integer> TRANS_CODE_LIST;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PointCardLogTypeEnum value : PointCardLogTypeEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    private final Integer code;
    private final Integer transCode;

    PointCardLogTypeEnum(Integer code, Integer transCode) {
        this.code = code;
        this.transCode = transCode;
    }

    public static Integer getTransCodeByCode(Integer code) {
        for (PointCardLogTypeEnum value : PointCardLogTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getTransCode();
            }
        }
        return null;
    }
}
