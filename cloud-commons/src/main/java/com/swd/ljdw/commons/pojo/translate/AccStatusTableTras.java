package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description AccStatusTableTras
 * @Author wangyi
 * @Date 2024-11-02
 */
@Getter
public enum AccStatusTableTras {
    /** 开 */
    ON(321),
    /** 关 */
    OFF(400),
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (AccStatusTableTras value : AccStatusTableTras.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;
    
    AccStatusTableTras(Integer transCode) {
        this.transCode = transCode;
    }
    
}
