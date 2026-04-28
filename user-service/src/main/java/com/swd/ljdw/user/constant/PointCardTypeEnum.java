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
public enum PointCardTypeEnum {
    /** 普通导入点 */
    ANNUAL_IMPORT(1, 102),
    /** 终身导入点 */
    LIFE_IMPORT(2, 103),
    /** 年卡 */
    ANNUAL_RENEW_CARD(3, 104),
    /** 终身卡 */
    LIFE_RENEW_CARD(4, 105),
    ;

    public static final List<Integer> TRANS_CODE_LIST;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PointCardTypeEnum value : PointCardTypeEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    private final Integer code;
    private final Integer transCode;

    PointCardTypeEnum(Integer code, Integer transCode) {
        this.code = code;
        this.transCode = transCode;
    }

    public static Integer getTransCodeByCode(Integer code) {
        for (PointCardTypeEnum value : PointCardTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getTransCode();
            }
        }
        return null;
    }
}
