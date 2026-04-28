package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Getter
public enum ServiceProviderDeviceHeaders {
    /** 设备名称 */
    MACHINE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** imei */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 型号 */
    MACHINE_TYPE(TabelHeadersTranscodeConstant.MACHINE_TYPE),
    /** 套餐状态 */
    PACKAGE_STATE(182),
    /** 状态 */
    STATE(61),
    /** 绑定手机 */
    BOUND_PHONE(183),
    /** 分组 */
    GROUP_NAME(78),
    /** 激活时间 */
    ACTIVE_TIME(76),
    /** 到期时间 */
    EXPIRE_TIME(179)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ServiceProviderDeviceHeaders value : ServiceProviderDeviceHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    ServiceProviderDeviceHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
