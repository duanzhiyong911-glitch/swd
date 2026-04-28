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
public enum OilStaTableHeaders {
    /** 燃料统计 */
    FUEL_STATISTICS(315),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 车牌号 */
    PLATE_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 油耗 */
    FUEL_CONSUMPTION(TabelHeadersTranscodeConstant.FUEL_CONSUMPTION),
    /** 行驶里程 */
    DRIVING_MILEAGE(287),
    /** 平均速度 */
    AVERAGE_SPEED(288),
    /** 平均油耗 */
    AVERAGE_FUEL_CONSUMPTION(TabelHeadersTranscodeConstant.AVERAGE_FUEL_CONSUMPTION),
    /** 加油次数 */
    FUEL_TIMES(TabelHeadersTranscodeConstant.FUEL_TIMES),
    /** 加油总量 */
    FUEL_TOTAL(TabelHeadersTranscodeConstant.FUEL_TOTAL),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 类型 */
    TYPE(292),
    /** 时间 */
    TIME(326),
    /** 总量 */
    FUEL_TOTAL2(381),
    /** 加油时间 */
    REFUELING_TIME(TabelHeadersTranscodeConstant.DURATION),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 偷油次数 */
    FUEL_THEFT_TIMES(TabelHeadersTranscodeConstant.FUEL_THEFT_TIMES),
    /** 偷油总量 */
    TOTAL_FUEL_THEFT_AMOUNT(TabelHeadersTranscodeConstant.THEFT_FUEL_TOTAL),
    /** 事件 */
    EVENT(319),
    /** 油量事件 */
    FUEL_EVENTS(320)

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (OilStaTableHeaders value : OilStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    OilStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
