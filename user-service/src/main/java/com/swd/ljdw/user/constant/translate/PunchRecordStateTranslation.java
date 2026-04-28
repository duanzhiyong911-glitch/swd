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
public enum PunchRecordStateTranslation {
    /**正常 */
    NORMAL(522, PunchRecordConstant.stateEnum.NORMAL.getCode()),
    /**早退 */
    LEAVE_EARLY(523,PunchRecordConstant.stateEnum.LEAVE_EARLY.getCode()),
    /**迟到 */
    LATE(524,PunchRecordConstant.stateEnum.LATE.getCode());
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    public static final Map<Integer,Integer> CODE_TRANS_CODE_MAP;
    static {
        HashMap<Integer, Integer> map = new HashMap<>();
        List<Integer> temp = new LinkedList<>();
        for (PunchRecordStateTranslation value : PunchRecordStateTranslation.values()) {
            temp.add(value.getTransCode());
            map.put(value.getCode(),value.getTransCode());
        }
        CODE_TRANS_CODE_MAP = Collections.unmodifiableMap(map);
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    private final Integer transCode;
    private Integer code;

    PunchRecordStateTranslation(Integer transCode, Integer code) {
        this.transCode = transCode;
        this.code = code;
    }
}
