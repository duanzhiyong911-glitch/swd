package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description TempHumidAlarmTableHeaders
 * @Author wangyi
 * @Date 2024-11-05
 */
@Getter
public enum TempHumidAlarmTableHeaders {
    /**
     * 温湿度报警汇总
     */
    TEMP_AND_HUMIDITY_ALARM_SUMMARY(339),
    /**
     * 统计时间
     */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /**
     * 制表时间
     */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /**
     * 序号
     */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /**
     * 分组
     */
    GROUP(330),
    /**
     * 设备名称
     */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /**
     * 超高温次数
     */
    ULTRA_HIGH_TEMPERATURE_COUNT(340),
    /**
     * 超高温总时长
     */
    ULTRA_HIGH_TEMPERATURE_TOTAL_DURATION(341),
    /**
     * 超低温次数
     */
    ULTRA_LOW_TEMPERATURE_COUNT(342),
    /**
     * 超低温总时长
     */
    ULTRA_LOW_TEMPERATURE_TOTAL_DURATION(343),
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (TempHumidAlarmTableHeaders value : TempHumidAlarmTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    // TODO 翻译编码
    private final Integer transCode;
    
    TempHumidAlarmTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
