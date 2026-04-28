package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.user.constant.PunchRecordConstant;
import lombok.Getter;

import java.util.*;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum PunchRecordWorkTranslation {
    /** 上班 */
    ON_WORK(520, PunchRecordConstant.workTypeEnum.ON_WORK.getCode()),
    /** 下班 */
    OFF_WORK(521,PunchRecordConstant.workTypeEnum.OFF_WORK.getCode()),
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    public static final Map<Integer,Integer> CODE_TRANS_CODE_MAP;

    static {
        HashMap<Integer, Integer> map = new HashMap<>();
        List<Integer> temp = new LinkedList<>();
        for (PunchRecordWorkTranslation value : PunchRecordWorkTranslation.values()) {
            temp.add(value.getTransCode());
            map.put(value.getCode(),value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
        CODE_TRANS_CODE_MAP = Collections.unmodifiableMap(map);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    private final Integer transCode;
    private Integer code;



    PunchRecordWorkTranslation(Integer transCode, Integer code) {
        this.transCode = transCode;
        this.code = code;
    }
}
