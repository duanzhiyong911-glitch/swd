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
public enum StaOverviewTableHeaders {
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 总里程 */
    TOTAL_MILEAGE(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    /** 总计超速(次) */
    TOTAL_OVER_SPEED_TIMES(TabelHeadersTranscodeConstant.TOTAL_OVERSPEED_TIMES),
    /** 总计停留(次) */
    TOTAL_STOP_TIMES(TabelHeadersTranscodeConstant.TOTAL_STOP_TIMES),
    /** 运行总览 */
    STATISTICS_OVERVIEW(TabelHeadersTranscodeConstant.STATISTICS_OVERVIEW),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 设备数量 */
    DEVICE_COUNT(TabelHeadersTranscodeConstant.DEVICE_COUNT),
    /** 序号 */
    SERIAL_NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 里程 */
    MILEAGE(TabelHeadersTranscodeConstant.MILEAGE),
    /** 超速(次) */
    OVER_SPEED_TIMES(TabelHeadersTranscodeConstant.OVER_SPEED_TIMES),
    /** 停留(次) */
    STOP_TIMES(TabelHeadersTranscodeConstant.STOP_TIMES),
    /** 所属客户 */
    ENT_NAME(TabelHeadersTranscodeConstant.ENT_NAME),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (StaOverviewTableHeaders value : StaOverviewTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    StaOverviewTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
