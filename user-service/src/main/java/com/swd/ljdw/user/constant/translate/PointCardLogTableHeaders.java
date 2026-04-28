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
public enum PointCardLogTableHeaders {
    /** 点卡类型 */
    POINT_CARD_TYPE(87),
    /** 操作类型 */
    OPERATION_TYPE(88),
    /** 操作员 */
    OPERATOR(89),
    /** 目标客户 */
    TARGET_CUSTOMERS(90),
    /** 订单号 */
    BUS_TRADE_NO(113),
    /** 目标设备 */
    IMEI(91),
    /** 收支类型 */
    TYPE_OF_INCOME_AND_EXPENDITURE(92),
    /** 收支明细 */
    INCOME_AND_EXPENDITURE_DETAILS(93),
    /** 余额 */
    BALANCE(94),
    /** 日期 */
    DATE(TabelHeadersTranscodeConstant.DATE),
    /** 备注 */
    REMARKS(TabelHeadersTranscodeConstant.REMARKS),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PointCardLogTableHeaders value : PointCardLogTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    PointCardLogTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
