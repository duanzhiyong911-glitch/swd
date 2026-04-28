package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/9/12
 */
@Getter
public enum PunchRecordTableHeaders {
    /** 设备名称*/
    DEVICE_NAME(51),
    /** 部门 */
    DEPARTMENT(314),
    /** 日期 */
    DATE(95),
    /** 类型 */
    TYPE(292),
    /** 打卡时间 */
    PUNCH_TIME(222),
    /** 状态 */
    STATE(61),
    /** 打卡位置 */
    PUNCH_LOCATION(525)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (PunchRecordTableHeaders value : PunchRecordTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;
    private final Integer transCode;

    PunchRecordTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
