package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.*;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Getter
public enum EntType {
    /**
     * 经销商
     */
    DISTRIBUTOR(0, 280, UserConstant.USER_BUZ_TOB),
    /**
     * 服务商
     */
    SERVICE_PROVIDER(1, 281, UserConstant.USER_BUZ_TOC),
    /**
     * 政企
     */
    GOVERNMENT_ENTERPRISE(2, 282, UserConstant.USER_BUZ_TOB),
    /**
     * 普通用户
     */
    COMMON_USER(3, 382, UserConstant.USER_BUZ_TOB),
    // 4 终端用户  仅用于页面展示用户类型（反馈、日志管理）

    // 5 B端管理  仅用于页面展示用户类型（反馈、日志管理）
    ;

    public static final List<Integer> TRANS_CODE_LIST;

    public static final Map<Integer/* buzType */, List<EntType>> BUZ_TYPE_ENT_TYPE_MAP;

    static {
        List<Integer> tempList = new LinkedList<>();
        for (EntType value : EntType.values()) {
            tempList.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(tempList);

        Map<Integer, List<EntType>> tempMap = new HashMap<>();
        for (EntType value : EntType.values()) {
            List<EntType> entTypeList = tempMap.computeIfAbsent(value.getBuzType(), buzType -> new ArrayList<>());
            entTypeList.add(value);
        }
        BUZ_TYPE_ENT_TYPE_MAP = Collections.unmodifiableMap(tempMap);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer value;
    private final Integer transCode;
    private final Integer buzType;

    EntType(Integer value, Integer transCode, Integer buzType) {
        this.value = value;
        this.transCode = transCode;
        this.buzType = buzType;
    }

    public boolean isMatch(Integer entType) {
        return Objects.equals(getValue(), entType);
    }

    public static EntType getByValue(Integer value) {
        for (EntType entType : EntType.values()) {
            if (entType.isMatch(value)) {
                return entType;
            }
        }
        throw new IllegalArgumentException();
    }
}
