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
public enum DriveStaExportTableHeaders {
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 急转弯 */
    SHARP_TURN(TabelHeadersTranscodeConstant.SHARP_TURN),
    /** 急加速 */
    ACCELERATION(TabelHeadersTranscodeConstant.RAPID_ACCELERATION),
    /** 急减速 */
    SLOW_DOWN(TabelHeadersTranscodeConstant.RAPID_DECELERATION)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DriveStaExportTableHeaders value : DriveStaExportTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DriveStaExportTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
