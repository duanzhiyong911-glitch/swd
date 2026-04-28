package com.swd.ljdw.commons.pojo.translate;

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
public enum FleetDrivingStatisticsTableHeaders {
    /** 轨迹回放 */
    Driving_Statistics(13),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 总里程 */
    TOTAL_MILEAGE(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    /** Sport */
    Sport(310),
    /** Idle */
    Idle(232),
    /** Still */
    Still(68),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (FleetDrivingStatisticsTableHeaders value : FleetDrivingStatisticsTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    FleetDrivingStatisticsTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
