package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum CarChargingStaTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 开始时间 */
    START_TIME(52),
    /** 开始电量百分比 */
    START_POWER_PERCENT(36),
    /** 结束时间 */
    END_TIME(53),
    /** 结束电量百分比 */
    END_POWER_PERCENT(37),
    /** 累计电量百分比 */
    ACCUMULATE_POWER_PERCENT(38),
    /** 累计充电时间 */
    ACCUMULATE_CHARGING_TIME(39),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS)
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
    // TODO 翻译编码
    private final Integer transCode;

    CarChargingStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
