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
public enum TemperatureStaHeaders {
    /** 序号 */
    NUMBER(60663),
//    /** 开始时间 */
//    START_TIME(52),
//    /** 结束时间 */
//    END_TIME(53),

    TIME(326),
    /** 温度 */
    TEMPERATURE(345),
    /** 温度1 */
    TEMPERATURE_1(60334),
    /** 温度2 */
    TEMPERATURE_2(60335),
    /** 温度3 */
    TEMPERATURE_3(60336),

    /** 地址 */
    ADDRESS(7),

    TEMPERATURE_STATISTICS(264),
    STATISTICS_DATE(9),
    TABULATION_TIME(15),

    // "Device Name","IMEI","Plate No."
    DEVICE_NAME(51),
    IMEI(18),
    PLATE_NO(44),

//    /** 温度范围 */
//    TEMPERATURE_RANGE(245),
//    /** 经纬度 */
//    LONGITUDE_AND_LATITUDE(246),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (TemperatureStaHeaders value : TemperatureStaHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    TemperatureStaHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
