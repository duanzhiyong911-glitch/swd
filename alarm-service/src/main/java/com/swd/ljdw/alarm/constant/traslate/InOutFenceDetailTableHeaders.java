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
public enum InOutFenceDetailTableHeaders {
    /** 出入围栏详单 */
    DETAILED_LIST_OF_GEOFENCE_ALARM(29),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** 围栏名称 */
    FENCE_NAME(21),
    /** 围栏类型 */
    FENCE_TYPE(22),
    /** 入围栏时间 */
    GEOFENCE_IN_ALARM_TIME(31),
    /** 出围栏时间 */
    GEOFENCE_OUT_ALARM_TIME(32),
    /** 停留时间 */
    STATIC_TIME(28)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (InOutFenceDetailTableHeaders value : InOutFenceDetailTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    // TODO 翻译编码
    private final Integer transCode;

    InOutFenceDetailTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
