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
public enum StaOverviewTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 里程 */
    MILEAGE(TabelHeadersTranscodeConstant.MILEAGE),
    /** 超速(次) */
    OVER_SPEED_TIMES(TabelHeadersTranscodeConstant.OVER_SPEED_TIMES),
    /** 停留(次) */
    STOP_TIMES(TabelHeadersTranscodeConstant.STOP_TIMES),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (StaOverviewTableHeaders value : StaOverviewTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    StaOverviewTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
