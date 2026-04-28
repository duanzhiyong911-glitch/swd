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
public enum ComplexListTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 客户 */
    CUSTOMER(30),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 车牌号 */
    CAR_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** SIM卡号 */
    SIM_CARD(70),
    /** ICCID */
    ICCID(77),
    /** 状态 */
    STATUS(61),
    /** 设备类型 */
    MACHINE_TYPE(TabelHeadersTranscodeConstant.MACHINE_TYPE),
    /** 导入时间 */
    IMPORT_TIME(72),
    /** 用户到期 */
    SERVICE_DUE(TabelHeadersTranscodeConstant.CUSTOMER_DUE),
    /** 平台到期 */
    PLATFORM_DUE(TabelHeadersTranscodeConstant.PLATFORM_DUE),
    /** 销售时间 */
    SALE_TIME(TabelHeadersTranscodeConstant.SALE_TIME),
    /** 激活时间 */
    ACTIVE_TIME(76),
    /** 分组名称 */
    GROUP_NAME(78),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ComplexListTableHeaders value : ComplexListTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    ComplexListTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
