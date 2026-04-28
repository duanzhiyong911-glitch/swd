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
public enum OverSpeedDetailTableHeaders {
    /** 超速详单 */
    OVER_SPEED_DETAIL(TabelHeadersTranscodeConstant.OVER_SPEED_DETAIL),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 总计超速(次) */
    TOTAL_OVER_SPEED_TIMES(TabelHeadersTranscodeConstant.TOTAL_OVERSPEED_TIMES),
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
    START_TIME(TabelHeadersTranscodeConstant.START_TIME),
    /** 结束时间 */
    END_TIME(TabelHeadersTranscodeConstant.END_TIME),
    /** 速度 */
    SPEED(TabelHeadersTranscodeConstant.SPEED),
    /** 限速 */
    SPEED_LIMIT(TabelHeadersTranscodeConstant.SPEED_LIMIT),
    /** 时长 */
    DURATION(TabelHeadersTranscodeConstant.DURATION),
    /** 距离 */
    DISTANCE(TabelHeadersTranscodeConstant.DISTANCE),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (OverSpeedDetailTableHeaders value : OverSpeedDetailTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    OverSpeedDetailTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
