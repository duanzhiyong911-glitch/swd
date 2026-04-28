package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.google.common.collect.Lists;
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
public enum MileageStatisticsTableHeaders {
    /** 里程统计 */
    Mileage_Statistics(255),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 统计范围 */
    Scope_of_statistics(304),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 总里程 */
    TOTAL_MILEAGE(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    ;
    public static final List<Integer> TRANS_CODE_LIST = Lists.newArrayList(255,15,304,51,237);

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    MileageStatisticsTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
