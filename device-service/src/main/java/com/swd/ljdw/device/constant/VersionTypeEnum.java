package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.constant.VersionConstant;
import lombok.Getter;

import java.util.*;

/**
 * @author LSY
 * @since 2025/6/18
 */
@Getter
public enum VersionTypeEnum {
    FREE(VersionConstant.VersionType.FREE, 10206),
    CHARGE(VersionConstant.VersionType.CHARGE, 10207)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (VersionTypeEnum value : VersionTypeEnum.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer type;
    private final Integer transCode;

    VersionTypeEnum(Integer type, Integer transCode) {
        this.type = type;
        this.transCode = transCode;
    }

    public static Map<Integer, String> getTypeDescMap(Map<Integer, String> transMap) {
        Map<Integer, String> typeDescMap = new HashMap<>(transMap.size());
        for (VersionTypeEnum value : VersionTypeEnum.values()) {
            typeDescMap.put(value.getType(), transMap.get(value.getTransCode()));
        }
        return typeDescMap;
    }
}
