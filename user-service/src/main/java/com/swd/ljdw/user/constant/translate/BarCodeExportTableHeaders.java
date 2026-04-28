package com.swd.ljdw.user.constant.translate;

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
public enum BarCodeExportTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备归属 */
    DEVICE_BELONG_NAME(30),
    /** 扫码时间 */
    CODE_SCAN_TIME(TabelHeadersTranscodeConstant.CODE_SCAN_TIME),
    /** 条码 */
    BARCODE(TabelHeadersTranscodeConstant.BARCODE),
    /** 经度 */
    LONGITUDE(TabelHeadersTranscodeConstant.LONGITUDE),
    /** 纬度 */
    LATITUDE(TabelHeadersTranscodeConstant.LATITUDE),
    /** 地址 */
    ADDRESS(7),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (BarCodeExportTableHeaders value : BarCodeExportTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    BarCodeExportTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
