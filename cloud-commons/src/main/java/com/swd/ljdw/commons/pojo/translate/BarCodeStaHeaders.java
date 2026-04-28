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
public enum BarCodeStaHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 车辆归属 */
    DEVICE_BELONG_NAME(69),
    /** 扫码时间 */
    CODE_SCAN_TIME(233),
    /** 条码 */
    BARCODE(234),
    /** 经度 */
    LONGITUDE(TabelHeadersTranscodeConstant.LONGITUDE),
    /** 纬度 */
    LATITUDE(TabelHeadersTranscodeConstant.LATITUDE)

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (BarCodeStaHeaders value : BarCodeStaHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    BarCodeStaHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
