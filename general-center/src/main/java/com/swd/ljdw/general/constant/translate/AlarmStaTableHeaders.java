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
public enum AlarmStaTableHeaders {
    /** 报警统计 */
    ALERT_STATISTICS(TabelHeadersTranscodeConstant.ALERT_STATISTICS),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间  */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 车牌号码 */
    PLATE_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** 报警（次） */
    ALARM_TIMES(TabelHeadersTranscodeConstant.ALARM_TIMES),
    /** 序号 */
    SERIAL_NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 日期 */
    DATE(TabelHeadersTranscodeConstant.DATE),
    /** 总天数 */
    TOTAL_NUMBER_OF_DAYS(TabelHeadersTranscodeConstant.TOTAL_NUMBER_OF_DAYS),

    ;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (AlarmStaTableHeaders value : AlarmStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    AlarmStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
