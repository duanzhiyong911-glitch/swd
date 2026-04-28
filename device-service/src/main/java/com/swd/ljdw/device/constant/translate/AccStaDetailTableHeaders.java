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
public enum AccStaDetailTableHeaders {
    /** acc统计 */
    ACC_STATISTICS(60),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 设备号(IMEI) */
    IMEI(91004),
    /** 车牌号 */
    CAR_NO(TabelHeadersTranscodeConstant.PLATE_NO),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    /** 序号 */
    NUMBER(91003),
    /** 状态 */
    STATUS(61),
    /** 开始时间 */
    START_TIME(52),
    /** 结束时间 */
    END_TIME(53),
    /** 运动时长 */
    RUNNING_TIME(185),
    /** 地址 */
    ADDRESS(TabelHeadersTranscodeConstant.ADDRESS),
    /**
     * ACC总打火时长
     */
    CUMULATIVE_OPENING_TIME(TabelHeadersTranscodeConstant.CUMULATIVE_OPENING_TIME)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (AccStaDetailTableHeaders value : AccStaDetailTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    AccStaDetailTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
