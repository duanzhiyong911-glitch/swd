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
public enum DistanceStaTableHeaders {
    /** 行程统计 */
    DISTANCE_STATISTICS(214),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 行程次数 */
    DISTANCE_TIMES(215),
    /** 总里程 */
    Total_mileage(TabelHeadersTranscodeConstant.TOTAL_MILEAGE),
    /** 总行驶时长 */
    Driving_time(TabelHeadersTranscodeConstant.TOTAL_DRIVING_TIME),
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
    START_TIME(TabelHeadersTranscodeConstant.START_TIME),
    /** 结束时间 */
    END_TIME(TabelHeadersTranscodeConstant.END_TIME),
    /** 里程 */
    MILEAGE(TabelHeadersTranscodeConstant.MILEAGE),
    /** 行驶时长 */
    DRIVING_TIME(TabelHeadersTranscodeConstant.DRIVING_TIME),
    /** 开始位置 */
    START_LOCATION(TabelHeadersTranscodeConstant.START_LOCATION),
    /** 结束位置 */
    END_LOCATION(TabelHeadersTranscodeConstant.END_LOCATION),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 平均速度 */
    AVERAGE_SPEED(TabelHeadersTranscodeConstant.AVERAGE_SPEED),
    /** 最高速度 */
    MAX_SPEED(TabelHeadersTranscodeConstant.MAX_SPEED),
    /** 停留次数 */
    STOP_TIMES(TabelHeadersTranscodeConstant.STOP_TIMES),
    /** 停留时长 */
    STOP_DURATION(TabelHeadersTranscodeConstant.STOP_DURATION),
    /** 停留 */
    STAYING(TabelHeadersTranscodeConstant.STAYING),
    /** 行驶*/
    DRIVING(TabelHeadersTranscodeConstant.DRIVING),
    /** 状态*/
    STATUS(TabelHeadersTranscodeConstant.STATUS),
    /** 时长 */
    DURATION(TabelHeadersTranscodeConstant.DURATION),
    /** 里程 */
    MILEAGE_REL(TabelHeadersTranscodeConstant.MILEAGE_REL)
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
