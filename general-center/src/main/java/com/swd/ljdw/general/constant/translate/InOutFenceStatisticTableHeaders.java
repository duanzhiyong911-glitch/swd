package com.swd.ljdw.general.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zcone
 */
@Getter
public enum InOutFenceStatisticTableHeaders {
    /** 出入围栏统计 */
    ENTRY_AND_EXIT_FENCE_STATISTICS(23),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 围栏名称 */
    FENCE_NAME(21),
    /** 围栏类型 */
    FENCE_TYPE(22),
    /** 入围栏车次数 */
    NUMBER_OF_VEHICLES_ENTERING_THE_FENCE(24),
    /** 出围栏车次数 */
    NUMBER_OF_VEHICLES_OUT_OF_THE_FENCE(25),
    /** 出入围栏车辆数 */
    NUMBER_OF_VEHICLES_ENTERING_AND_LEAVING_THE_FENCE(26),
    /** 平均停留时长 */
    AVERAGE_LENGTH_OF_STAY(27)
    ;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (InOutFenceStatisticTableHeaders value : InOutFenceStatisticTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    InOutFenceStatisticTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
