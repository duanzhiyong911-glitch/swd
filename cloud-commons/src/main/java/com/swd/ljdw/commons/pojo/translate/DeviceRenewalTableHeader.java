package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author lrk
 * @date 2025/10/25
 */
@Getter
public enum DeviceRenewalTableHeader {

    /**
     * 待续费设备
     */
    DEVICES_AWAITING_RENEWAL(TabelHeadersTranscodeConstant.DEVICES_AWAITING_RENEWAL),

    /**
     * 到期不续
     */
    NOT_RENEWED_UPON_EXPIRATION(TabelHeadersTranscodeConstant.NOT_RENEWED_UPON_EXPIRATION),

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
     * 设备名称
     */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),

    /**
     * 设备号(IMEI)
     */
    IMEI(TabelHeadersTranscodeConstant.IMEI),

    /**
     * 车牌号
     */
    PLATE_NO(TabelHeadersTranscodeConstant.PLATE_NO),

    /**
     * 设备类型
     */
    MACHINE_TYPE(TabelHeadersTranscodeConstant.MACHINE_TYPE),

    /**
     * 所属客户
     */
    ENT_NAME(TabelHeadersTranscodeConstant.ENT_NAME),

    /**
     * 服务版本
     */
    SERVICE_VER(TabelHeadersTranscodeConstant.SERVICE_VER),

    /**
     * 到期倒计时
     */
    COUNTDOWN_TO_EXPIRATION(TabelHeadersTranscodeConstant.COUNTDOWN_TO_EXPIRATION),

    /**
     * 到期类型
     */
    EXPIRE_TYPE(TabelHeadersTranscodeConstant.EXPIRE_TYPE),

    /**
     * 平台到期
     */
    PLATFORM_EXPIRATION_TIME(TabelHeadersTranscodeConstant.EXPIRE_TIME),

    /**
     * 用户到期
     */
    USER_EXPIRATION_TIME(4750),
    ;

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DeviceRenewalTableHeader value : DeviceRenewalTableHeader.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DeviceRenewalTableHeader(Integer transCode) {
        this.transCode = transCode;
    }

}
