package com.swd.ljdw.general.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;
import org.aspectj.apache.bcel.generic.TABLESWITCH;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zcone
 */
@Getter
public enum CarChargingStaTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 开始时间 */
    START_TIME(TabelHeadersTranscodeConstant.START_TIME),
    /** 开始电量 */
    START_POWER_PERCENT(TabelHeadersTranscodeConstant.START_POWER_PERCENT),
    /** 结束时间 */
    END_TIME(TabelHeadersTranscodeConstant.END_TIME),
    /** 结束电量 */
    END_POWER_PERCENT(TabelHeadersTranscodeConstant.END_POWER_PERCENT),
    /** 累计充电量 */
    ACCUMULATE_POWER_PERCENT(TabelHeadersTranscodeConstant.ACCUMULATE_POWER_PERCENT),
    /** 累计时间 */
    ACCUMULATE_CHARGING_TIME(TabelHeadersTranscodeConstant.ACCUMULATE_CHARGING_TIME),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /** 充电统计 */
    CHARGING_STATISTICS(TabelHeadersTranscodeConstant.CHARGING_STATISTICS),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (CarChargingStaTableHeaders value : CarChargingStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    CarChargingStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
