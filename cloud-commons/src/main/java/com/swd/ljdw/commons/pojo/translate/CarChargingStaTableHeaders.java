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
public enum CarChargingStaTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 开始时间 */
    START_TIME(52),
    /** 开始电量 */
    START_POWER_PERCENT(210),
    /** 结束时间 */
    END_TIME(53),
    /** 结束电量 */
    END_POWER_PERCENT(211),
    /** 累计充电量 */
    ACCUMULATE_POWER_PERCENT(212),
    /** 累计时间 */
    ACCUMULATE_CHARGING_TIME(213),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),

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
