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
public enum ExportTaskEmailMsgLineTranslation {
    /** 导出类型 */
    REPORT_TYPE(250),
    /** 开始时间 */
    START_TIME(52),
    /** 结束时间 */
    END_TIME(53),
    /** 创建时间 */
    CREATE_TIME(251),
    /** 创建时间 */
    DEVICE_COUNT(TabelHeadersTranscodeConstant.DEVICE_COUNT),
    /** 创建时间 */
    DOWNLOAD_LINK(253),
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ExportTaskEmailMsgLineTranslation value : ExportTaskEmailMsgLineTranslation.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    ExportTaskEmailMsgLineTranslation(Integer transCode) {
        this.transCode = transCode;
    }
}
