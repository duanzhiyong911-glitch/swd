package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description TempHumidHisTableHeaders
 * @Author wangyi
 * @Date 2024-11-04
 */
@Getter
public enum TempHumidHisTableHeaders {
    TEMP_AND_HUMIDITY_DYNAMICS (344),
    STATISTICS_DATE (TabelHeadersTranscodeConstant.STATISTICS_DATE),
    TABULATION_TIME (TabelHeadersTranscodeConstant.TABULATION_TIME),
    DEVICE_NAME (TabelHeadersTranscodeConstant.DEVICE_NAME),
    NUMBER (TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    TEMPERATURE (TabelHeadersTranscodeConstant.TEMPERATURE),
    HUMIDITY (TabelHeadersTranscodeConstant.HUMIDITY),
    TIME (326),
    ADDRESS (TabelHeadersTranscodeConstant.ADDRESS),
    MAXIMUM_TEMPERATURE (347),
    MINIMUM_TEMPERATURE (348),
    MAXIMUM_HUMIDITY (349),
    MINIMUM_HUMIDITY (350),
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (TempHumidHisTableHeaders value : TempHumidHisTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;
    
    TempHumidHisTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
