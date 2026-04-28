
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
public enum DrivingAnalysisHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 归属客户 */
    CUSTOMER(30),
    /** IMEI */
    IMEI(TabelHeadersTranscodeConstant.IMEI),
    /** 里程 */
    MILEAGE(216),
    /** 行驶时长 */
    DRIVING_TIME(217),
    /** 急转弯 */
    SHARP_TURN(TabelHeadersTranscodeConstant.SHARP_TURN),
    /** 急加速 */
    ACCELERATION(TabelHeadersTranscodeConstant.RAPID_ACCELERATION),
    /** 急减速 */
    SLOW_DOWN(TabelHeadersTranscodeConstant.RAPID_DECELERATION),
    /** 开始时间 */
    START_TIME(52),
    /** 开始位置 */
    START_LOCATION(218),
    /** 结束时间 */
    END_TIME(53),
    /** 结束位置 */
    END_LOCATION(219),
    /** 次 */
    TIMES(TabelHeadersTranscodeConstant.TIMES),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DrivingAnalysisHeaders value : DrivingAnalysisHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DrivingAnalysisHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
