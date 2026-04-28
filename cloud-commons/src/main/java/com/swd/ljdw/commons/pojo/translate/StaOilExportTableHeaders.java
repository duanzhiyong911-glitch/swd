package com.swd.ljdw.commons.pojo.translate;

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
public enum StaOilExportTableHeaders {
    /** 主油箱 */
    MAIN_FUEL_TANK(301),
    /** 副油箱 */
    AUXILIARY_TANK(302),
    /** 偷油 */
    FUEL_THEFT(368),
    /** 加油 */
    FUEL_UP(369),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (StaOilExportTableHeaders value : StaOilExportTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    StaOilExportTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
