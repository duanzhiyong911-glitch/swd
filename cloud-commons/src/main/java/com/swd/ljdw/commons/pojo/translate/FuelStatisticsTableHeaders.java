package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description FuelStatisticsTableHeaders
 * @Author wangyi
 * @Date 2024-11-02
 */
@Getter
public enum FuelStatisticsTableHeaders {
    /** 油量统计 */
    FUEL_STATISTICS(315),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 主油箱 */
    MAIN_FUEL_TANK(323),
    /** 副油箱 */
    AUXILIARY_TANK(324),
    /** 速度 */
    SPEED(TabelHeadersTranscodeConstant.SPEED),
    /** 加油速率 */
    FUEL_RATE(325),
    /** 时间 */
    TIME(326),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 油量明细 */
    FUEL_DETAILS(327),
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (FuelStatisticsTableHeaders value : FuelStatisticsTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;
    
    FuelStatisticsTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
    
}
