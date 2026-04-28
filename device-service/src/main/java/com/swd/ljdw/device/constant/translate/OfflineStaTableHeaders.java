package com.swd.ljdw.device.constant.translate;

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
public enum OfflineStaTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** SIM卡 */
    SIM_CARD(70),
    /** 设备类型 */
    MODEL(TabelHeadersTranscodeConstant.MACHINE_TYPE),
    /** 平台到期 */
    PLATFORM_EXPIRATION_TIME(TabelHeadersTranscodeConstant.PLATFORM_DUE),
    /** 用户到期 */
    USER_EXPIRATION_TIME(TabelHeadersTranscodeConstant.CUSTOMER_DUE),
    /** 当前定位时间 */
    CUR_LONG_TIME(TabelHeadersTranscodeConstant.CURRENT_LOCATION_TIME),
    /** 离线开始时间 */
    OFFLINE_START_TIME(TabelHeadersTranscodeConstant.OFFLINE_START_TIME),
    /** 离线时长 */
    OFFLINE_DURATION(4760),
    /** 地点 */
    PLACE(TabelHeadersTranscodeConstant.PLACE),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (OfflineStaTableHeaders value : OfflineStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    OfflineStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
