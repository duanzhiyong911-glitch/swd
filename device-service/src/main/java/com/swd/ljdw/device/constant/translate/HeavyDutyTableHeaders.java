package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Getter
public enum HeavyDutyTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 载重 */
    LOAD(TabelHeadersTranscodeConstant.LOAD),
    /** 速度 */
    SPEED(TabelHeadersTranscodeConstant.SPEED),
    /** 时间 */
    TIME(TabelHeadersTranscodeConstant.TIME),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (HeavyDutyTableHeaders value : HeavyDutyTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    HeavyDutyTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
