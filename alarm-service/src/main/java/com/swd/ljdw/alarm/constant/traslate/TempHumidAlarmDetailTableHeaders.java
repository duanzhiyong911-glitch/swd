package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description TempHumidAlarmDetailTableHeaders
 * @Author wangyi
 * @Date 2024-11-05
 */
@Getter
public enum TempHumidAlarmDetailTableHeaders {
    /** 温湿度报警详情 */
    TEMP_AND_HUMIDITY_ALARM_DETAIL(329),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 分组 */
    GROUP(TabelHeadersTranscodeConstant.GROUP),
    /** 子标签 */
    SUBTAG(TabelHeadersTranscodeConstant.SUBTAG),
    /** 平均温度 */
    AVERAGE_TEMPERATURE(TabelHeadersTranscodeConstant.AVERAGE_TEMPERATURE),
    /** 超温类型 */
    OVERTEMPERATURE_TYPE(TabelHeadersTranscodeConstant.OVERTEMPERATURE_TYPE),
    /** 超温时长 */
    OVERTEMPERATURE_DURATION(TabelHeadersTranscodeConstant.OVERTEMPERATURE_DURATION),
    /** 超温开始时间 */
    OVERTEMPERATURE_START_TIME(TabelHeadersTranscodeConstant.OVERTEMPERATURE_START_TIME),
    /** 超温结束时间 */
    OVERTEMPERATURE_END_TIME(TabelHeadersTranscodeConstant.OVERTEMPERATURE_END_TIME),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    ;
    
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (TempHumidAlarmDetailTableHeaders value : TempHumidAlarmDetailTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    // TODO 翻译编码
    private final Integer transCode;
    
    TempHumidAlarmDetailTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
