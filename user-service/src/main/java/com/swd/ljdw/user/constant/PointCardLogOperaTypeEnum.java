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
public enum PointCardLogOperaTypeEnum {
    /** 新生成 */
    NEW_GENERATION(1, 106),
    /** 消费 */
    CONSUME(2, 107),
    /** 转移 */
    TRANSFER(3, 108),
    /** 回收 */
    RECYCLE(4, 111),
    ;

    public static final List<Integer> TRANS_CODE_LIST;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PointCardLogOperaTypeEnum value : PointCardLogOperaTypeEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    private final Integer code;
    private final Integer transCode;

    PointCardLogOperaTypeEnum(Integer code, Integer transCode) {
        this.code = code;
        this.transCode = transCode;
    }

    public static Integer getTransCodeByCode(Integer code) {
        for (PointCardLogOperaTypeEnum value : PointCardLogOperaTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getTransCode();
            }
        }
        return null;
    }
}
