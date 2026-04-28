package com.swd.ljdw.function.pack.constant.translate;

import lombok.Getter;

import java.util.*;

/**
 * @author zcone
 */
@Getter
public enum VersionNameTranslate {
    /**
     * 基础版
     */
    BASIC_VERSION("基础版", 501),
    /**
     * 专业版
     */
    PROFESSIONAL_VERSION("专业版",502),
    /**
     * 标准版
     */
    STANDARD_VERSION("标准版",503),
    /**
     * 视频Pro版
     */
    VIDEO_VERSION("视频Pro版", 504),
    ;
    public static final Map<String,Integer> TRANS_CODE_MAP;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        Map<String,Integer> temp = new HashMap<>();
        ArrayList<Integer> list = new ArrayList<>();
        for (VersionNameTranslate value : VersionNameTranslate.values()) {
            temp.put(value.getVersionName(), value.getTransCode());
            list.add(value.getTransCode());
        }
        TRANS_CODE_MAP = Collections.unmodifiableMap(temp);
        TRANS_CODE_LIST = Collections.unmodifiableList(list);
    }

    private final String versionName;
    private final Integer transCode;

    VersionNameTranslate(String versionName, Integer transCode) {
        this.versionName = versionName;
        this.transCode = transCode;
    }
}
