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
public enum MileageStaTableHeaders {
    /** 里程统计 */
    Mileage_Statistics(255),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 日期 */
    DATE(TabelHeadersTranscodeConstant.DATE),
    /** 里程 */
    MILEAGE(TabelHeadersTranscodeConstant.MILEAGE),
    /** 超速(次) */
    OVER_SPEED_TIMES(TabelHeadersTranscodeConstant.OVER_SPEED_TIMES),
    /** 超速值 */
    OVER_SPEED_VALUE(239),
    /** 停留(次) */
    STOP_TIMES(TabelHeadersTranscodeConstant.STOP_TIMES),
    /** 油量（L） */
    OIL_CONSUME(241)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (MileageStaTableHeaders value : MileageStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    MileageStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
