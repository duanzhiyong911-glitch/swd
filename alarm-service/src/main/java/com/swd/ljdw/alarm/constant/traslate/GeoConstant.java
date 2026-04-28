package com.swd.ljdw.alarm.constant.traslate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.SourceErrorType;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * 电子围栏
 * @author: saiuna
 * @Date: 2020/12/2  11:00
 */
@Getter
public enum GeoConstant {
    /** 圆形 */
    FENCE_ROUND(0, 5),
    /** 多边形 */
    FENCE_POLYGON(1, 4),
    /** 行政 */
    FENCE_ADMINISTRATIVE(2, 3);

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (GeoConstant value : GeoConstant.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    private final Integer type;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    // TODO 翻译编码
    private final Integer transCode;

    GeoConstant(Integer type, Integer transCode) {
        this.type = type;
        this.transCode = transCode;
    }

    public static Integer getTransCodeByType(Integer type) {
        for (GeoConstant geoConstant : GeoConstant.values()) {
            if (Objects.equals(geoConstant.getType(), type)) {
                return geoConstant.getTransCode();
            }
        }
        throw new BaseException(SourceErrorType.SERVICE);
    }
}
