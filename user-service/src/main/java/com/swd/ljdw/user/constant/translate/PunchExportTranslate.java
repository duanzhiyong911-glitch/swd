package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zcone
 */
@Getter
public enum PunchExportTranslate {
    /** 未知司机 */
    UNKNOWN_DRIVER(526),
    /** 设备 */
    EQUIPMENT(527),
    /** 系统匹配 */
    SYSTEM_MATCHING(528),
    /** 正常打卡 */
    NORMAL_PUNCH(529),
    /** 正常退卡 */
    NORMAL_RETURN_PUNCH(530),
    /** 日 */
    DAY(40),
    /** 时 */
    TIME(41),
    /** 分 */
    MINUTES(42),
    /** 秒 */
    SECONDS(43)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PunchExportTranslate value : PunchExportTranslate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    PunchExportTranslate(Integer transCode) {
        this.transCode = transCode;
    }
}
