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
public enum DistanceStaTableHeaders {
    /** 行程统计 */
    DISTANCE_STATISTICS(214),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 行程次数 */
    DISTANCE_TIMES(215),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 车牌号 */
    CAR_NO(TabelHeadersTranscodeConstant.PLATE_NO),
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
    /** 里程 */
    MILEAGE(216),
    /** 行驶时长 */
    DRIVING_TIME(217),
    /** 开始位置 */
    START_LOCATION(218),
    /** 结束位置 */
    END_LOCATION(219),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 总里程 */
    Total_mileage(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    /** 总行驶时长 */
    Driving_time(TabelHeadersTranscodeConstant.TOTAL_DRIVING_TIME),
    /** 平均速度 */
    AVERAGE_SPEED(TabelHeadersTranscodeConstant.AVERAGE_SPEED),
    /** 最高速度 */
    MAX_SPEED(TabelHeadersTranscodeConstant.MAX_SPEED);
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DistanceStaTableHeaders value : DistanceStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DistanceStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
