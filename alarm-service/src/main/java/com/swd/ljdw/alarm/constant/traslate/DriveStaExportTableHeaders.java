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
public enum DriveStaExportTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 急转弯 */
    SHARP_TURN(TabelHeadersTranscodeConstant.SHARP_TURN),
    /** 急加速 */
    ACCELERATION(TabelHeadersTranscodeConstant.RAPID_ACCELERATION),
    /** 急减速 */
    SLOW_DOWN(TabelHeadersTranscodeConstant.RAPID_DECELERATION),
    /** 次 */
    TIMES(TabelHeadersTranscodeConstant.TIMES),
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
    // TODO 翻译编码
    private final Integer transCode;

    DriveStaExportTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
