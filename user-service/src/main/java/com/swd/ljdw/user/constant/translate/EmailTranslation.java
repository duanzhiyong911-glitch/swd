package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum EmailTranslation {
    /** 邮箱验证码 */
    TITLE(800),
    /** 尊敬的用户，平台验证码是:%s，该验证码30分钟内有效。如非本人操作，请忽略 */
    CONTEXT(801),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (EmailTranslation value : EmailTranslation.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    private final Integer transCode;

    EmailTranslation(Integer transCode) {
        this.transCode = transCode;
    }
}
