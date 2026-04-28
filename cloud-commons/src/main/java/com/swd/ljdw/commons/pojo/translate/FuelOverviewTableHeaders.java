package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description FuelOverviewTableHeaders
 * @Author wangyi
 * @Date 2024-11-02
 */
@Getter
public enum FuelOverviewTableHeaders {
    /** 油量总览 */
    OIL_VOLUME_OVERVIEW(328),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** 油耗 */
    FUEL_CONSUMPTION(TabelHeadersTranscodeConstant.FUEL_CONSUMPTION),
    /** 行驶里程 */
    DRIVING_MILEAGE(287),
    /** 平均速度 */
    AVERAGE_SPEED(288),
    /** 平均油耗 */
    AVERAGE_FUEL_CONSUMPTION(TabelHeadersTranscodeConstant.AVERAGE_FUEL_CONSUMPTION),
    /** 总加油次数 */
    FUEL_TIMES(542),
    /** 加油总计 */
    TOTAL_REFUELING_AMOUNT(TabelHeadersTranscodeConstant.FUEL_TOTAL),
    /** 总偷油次数 */
    FUEL_THEFT_TIMES(543),
    /** 偷油总量 */
    TOTAL_STOLEN_FUEL(TabelHeadersTranscodeConstant.THEFT_FUEL_TOTAL),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (FuelOverviewTableHeaders value : FuelOverviewTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    FuelOverviewTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
