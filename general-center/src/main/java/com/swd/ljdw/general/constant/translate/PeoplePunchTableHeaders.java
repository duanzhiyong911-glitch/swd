package com.swd.ljdw.general.constant.translate;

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
public enum PeoplePunchTableHeaders {
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** 日期 */
    DATE(TabelHeadersTranscodeConstant.DATE),
    /** 打卡类型 */
    PUNCH_TYPE(248),
    /** 打卡时间 */
    PUNCH_TIME(222),
    /** 打卡状态 */
    PUNCH_STATUS(225),
    /** 打卡地址 */
    PUNCH_ADDRESS(223),
    /** 人员打卡 */
    PEOPLE_PUNCH(TabelHeadersTranscodeConstant.PEOPLE_PUNCH),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PeoplePunchTableHeaders value : PeoplePunchTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    PeoplePunchTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
