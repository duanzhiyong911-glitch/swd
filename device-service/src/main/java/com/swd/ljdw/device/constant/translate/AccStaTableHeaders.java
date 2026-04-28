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
public enum AccStaTableHeaders {
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** ACC打开时间 */
    ACC_OPEN_TIME(TabelHeadersTranscodeConstant.ACC_OPEN_TIME),
    /** ACC关闭时间 */
    ACC_SHUTDOWN_TIME(TabelHeadersTranscodeConstant.ACC_SHUTDOWN_TIME)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (AccStaTableHeaders value : AccStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    AccStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
