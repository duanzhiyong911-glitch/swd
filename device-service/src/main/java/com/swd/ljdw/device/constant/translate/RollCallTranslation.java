package com.swd.ljdw.device.constant.translate;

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
public enum RollCallTranslation {
    /** 设备不存在 */
    DEVICE_DOES_NOT_EXIST(430),
    /** 设备不支持 */
    DEVICE_DOES_NOT_SUPPORT(431),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (RollCallTranslation value : RollCallTranslation.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    private final Integer transCode;

    RollCallTranslation(Integer transCode) {
        this.transCode = transCode;
    }
}
