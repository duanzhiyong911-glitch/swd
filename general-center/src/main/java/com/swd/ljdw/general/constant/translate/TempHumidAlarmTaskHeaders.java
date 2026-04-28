package com.swd.ljdw.general.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * 温湿度报表详单
 * @author zcone
 */
@Getter
public enum TempHumidAlarmTaskHeaders {

    Temperature_and_Humidity_Alert_Details(329),
    STATISTICS_DATE(9),
    TABULATION_TIME(15),
    DEVICE_NAME(51),

    /** 序号 */
    NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),

    Group(449),
    Subtag_id(331),
    Average_Temperature(332),
    Over_Temperature_Type(333),
    Over_Temperature_Duration(334),

    /** 地址 */
    Over_Temperature_Start_Time(335),

    Over_Temperature_End_Time(336),


    ADDRESS(7),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (TempHumidAlarmTaskHeaders value : TempHumidAlarmTaskHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    TempHumidAlarmTaskHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
