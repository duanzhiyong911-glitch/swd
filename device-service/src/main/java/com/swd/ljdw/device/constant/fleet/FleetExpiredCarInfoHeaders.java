package com.swd.ljdw.device.constant.fleet;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/7/10
 */
@Getter
public enum FleetExpiredCarInfoHeaders {
    EXPIRED_DEVICE(311),
    STATISTICAL_DEADLINE(312),
    SERIAL_NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    MODEL(313),
    EXPIRE_DATE(179),
    EXPIRED(62),
    /** 客户 */
    CUSTOMER(30),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (FleetExpiredCarInfoHeaders value : FleetExpiredCarInfoHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    FleetExpiredCarInfoHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
