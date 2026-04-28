package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2025/6/13
 */
@Getter
public enum ExportCarByParentIdHeaders {
    /** 设备名称 */
    MACHINE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** imei */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 车牌号 */
    CAR_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** SIM号码 */
    SIM_NO(70),
    /** 状态 */
    STATE(61),
    /** 型号 */
    MACHINE_TYPE(TabelHeadersTranscodeConstant.MACHINE_TYPE),
    /** 导入时间 */
    JOIN_TIME(72),
    /** 用户到期 */
    CUSTOMER_EXPIRED_TIME(TabelHeadersTranscodeConstant.CUSTOMER_DUE),
    /** 到期时间 */
    EXPIRE_TIME(TabelHeadersTranscodeConstant.EXPIRE_TIME),
    /** 销售时间 */
    SALE_TIME(TabelHeadersTranscodeConstant.SALE_TIME),
    /** 激活时间 */
    ACTIVE_TIME(76),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ExportCarByParentIdHeaders value : ExportCarByParentIdHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    ExportCarByParentIdHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
