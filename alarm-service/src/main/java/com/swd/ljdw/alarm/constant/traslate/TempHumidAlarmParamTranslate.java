package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description TempHumidAlarmParamTranslate
 * @Author wangyi
 * @Date 2024-11-05
 */
@Getter
public enum TempHumidAlarmParamTranslate {
    /** 超高温 */
    OVERTEMPERATURE(337),
    /** 超低温 */
    UNDERTEMPERATURE(338),
    ;
    
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (TempHumidAlarmParamTranslate value : TempHumidAlarmParamTranslate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    // TODO 翻译编码
    private final Integer transCode;
    
    TempHumidAlarmParamTranslate(Integer transCode) {
        this.transCode = transCode;
    }
}
