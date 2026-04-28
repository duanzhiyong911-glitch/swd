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
public enum CarStatusTranslate {
    /** 到期 */
    EXPIRED(62),
    /** 在线 */
    ONLINE(63),
    /** 离线 */
    OFFLINE(64),
    /** 未用 */
    UN_USE(65),
    /** 默认分组 */
    DEFAULT_GROUP(66),
    /**  */
    NORMAL(403),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (CarStatusTranslate value : CarStatusTranslate.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    CarStatusTranslate(Integer transCode) {
        this.transCode = transCode;
    }
}
