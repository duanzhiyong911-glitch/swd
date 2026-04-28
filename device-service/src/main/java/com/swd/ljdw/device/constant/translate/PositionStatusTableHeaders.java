package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

@Getter
public enum PositionStatusTableHeaders {
    /** 无效定位 */
    INVALID_POSITION(539),
    /** 有效定位 */
    VALID_POSITION(540),
    /** 外部电源 */
    EXTERNAL_POWER_SUPPLY(541),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PositionStatusTableHeaders value : PositionStatusTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    private final Integer transCode;

    PositionStatusTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
