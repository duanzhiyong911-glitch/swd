package com.swd.ljdw.commons.constant;

import java.util.regex.Pattern;

/**
 * 错误编码
 *
 * @author LSY
 * @since 2024/8/12
 */
public interface ErrorType {
    /** 未知简略编码 */
    String UNKNOWN_ABBREVIATED_ERROR_CODE = "00";
    /** 未知详尽编码 */
    String UNKNOWN_DETAILED_ERROR_CODE = "000";

    /** 错误来源编码校验模式 */
    Pattern SOURCE_PATTERN = Pattern.compile("^[A-Z]$");
    /** 简略编码校验模式 */
    Pattern ABBREVIATED_PATTERN = Pattern.compile("^[1-9][0-9]|0[0-9]$");
    /** 详尽编码校验模式 */
    Pattern DETAILED_PATTERN = Pattern.compile("^[1-9][0-9][0-9]|0[0-9][0-9]|00[0-9]$");

    /**
     * 获取前缀错误编码，仅用于构造下级错误码
     *
     * @return 前缀错误编码
     */
    String getPrefixErrorCode();

    /**
     * 获取翻译编码
     * @return 翻译编码
     */
    String getTransCode();

    /**
     * 获取错误编码
     *
     * @return 错误编码
     */
    String getErrorCode();

    /**
     * 获取错误描述
     *
     * @return 错误描述
     */
    String getErrorDesc();
}
