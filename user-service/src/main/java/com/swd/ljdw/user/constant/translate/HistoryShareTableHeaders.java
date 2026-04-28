package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/4/2
 */
@Getter
public enum HistoryShareTableHeaders {
    /** 分享名称 */
    NAME(114),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 开始时间 */
    START_TIME(52),
    /** 结束时间 */
    END_TIME(53),
    /** 状态 */
    STATUS(61),
    /** 创建时间 */
    CREATE_TIME(83),
    /** 备注 */
    REMARK(96)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (HistoryShareTableHeaders value : HistoryShareTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    // TODO 翻译编码
    private final Integer transCode;

    HistoryShareTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
