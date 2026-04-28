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
public enum SupervisorRelatedDeviceHeaders {
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 设备类型 */
    MACHINE_TYPE(TabelHeadersTranscodeConstant.MACHINE_TYPE)
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;

    static {
        List<Integer> temp = new LinkedList<>();
        for (SupervisorRelatedDeviceHeaders value : SupervisorRelatedDeviceHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    private final Integer transCode;

    SupervisorRelatedDeviceHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
