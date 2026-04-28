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
public enum StopDetailTableHeaders {
    /** 停留详单 */
    PARKING_DETAILS(249),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 总计停留(次) */
    TOTAL_STOP_TIMES(TabelHeadersTranscodeConstant.TOTAL_STOP_TIMES),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 车牌号 */
    PLATE_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 开始时间 */
    START_TIME(52),
    /** 结束时间 */
    END_TIME(53),
    /** 停留时间 */
    STATIC_TIME(28),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (StopDetailTableHeaders value : StopDetailTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    StopDetailTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
