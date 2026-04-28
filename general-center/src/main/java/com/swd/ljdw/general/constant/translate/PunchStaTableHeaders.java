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
public enum PunchStaTableHeaders {
    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 司机名称 */
    DRIVER_NAME(220),
    /** 卡号 */
    CARD_NUMBER(221),
    /** 设备名称 */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),
    /** 客户 */
    CUSTOMER(30),
    /** 打卡方式 */
    PUNCH_METHOD(224),
    /** 打卡状态 */
    PUNCH_STATUS(225),
    /** 打卡时间 */
    PUNCH_TIME(222),
    /** 打卡地址 */
    PUNCH_ADDRESS(223),
    /** 退卡方式 */
    WITHDRAWAL_METHOD(226),
    /** 退卡状态 */
    WITHDRAWAL_STATUS(227),
    /** 退卡时间 */
    WITHDRAWAL_TIME(228),
    /** 退卡地址 */
    WITHDRAWAL_ADDRESS(229),
    /** 时长 */
    DURATION(230),
    /** 里程 */
    MILEAGE(216),
    /** 司机打卡汇总 */
    DRIVER_PUNCH_STATISTICS(TabelHeadersTranscodeConstant.DRIVER_PUNCH_STATISTICS),
    /** 统计时间 */
    STATISTICS_DATE(TabelHeadersTranscodeConstant.STATISTICS_DATE),
    /** 制表时间 */
    TABULATION_TIME(TabelHeadersTranscodeConstant.TABULATION_TIME),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PunchStaTableHeaders value : PunchStaTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    PunchStaTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
