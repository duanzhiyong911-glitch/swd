package com.swd.ljdw.commons.enums;

import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.util.EnumSingletonMapChecker;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 错误来源错误类型<br/>
 * <b>不建议直接使用，仅无法确认细分一级错误类型{@link AbbreviatedErrorType}时使用</b><br/>
 * <br/>
 * 错误来源编码(构造函数中的sourceCode)要求：<br/>
 * <ul>
 *     <li>1个大写字母</li>
 *     <li>各来源编码具有唯一性</li>
 * </ul>
 *
 * @author LSY
 * @since 2024/8/12
 */
@Getter
public enum SourceErrorType implements ErrorType {
    /**
     * 客户端异常<br/>
     * C00000
     */
    CLIENT("C", "10003", "客户端异常"),
    /**
     * 服务异常<br/>
     * S00000
     */
    SERVICE("S", "10004", "服务异常"),
    /**
     * 第三方异常<br/>
     * T00000
     */
    THIRD_PARTY("T", "10005", "第三方异常");

    static {
        EnumSingletonMapChecker.check(SourceErrorType.class, SourceErrorType::getErrorCode);
    }

    /** 错误码前缀 */
    private final String prefixErrorCode;
    /** 翻译编码 */
    private final String transCode;
    /** 错误描述 */
    private final String errorDesc;
    /** 错误码 */
    private final String errorCode;

    SourceErrorType(String sourceCode, String transCode, String errorDesc) {
        if (StringUtils.isBlank(sourceCode)) {
            throw new IllegalArgumentException(this.getClass().getName() + " sourceCode is blank");
        }
        if (StringUtils.isBlank(transCode)) {
            throw new IllegalArgumentException(this.getClass().getName() + " transCode is blank");
        }
        if (!ErrorType.SOURCE_PATTERN.matcher(sourceCode).matches()) {
            throw new IllegalArgumentException(this.getClass().getName() + " sourceCode [" + sourceCode + "] is invalid");
        }
        this.prefixErrorCode = sourceCode;
        this.transCode = transCode;
        this.errorDesc = errorDesc;
        this.errorCode = this.prefixErrorCode + UNKNOWN_ABBREVIATED_ERROR_CODE + UNKNOWN_DETAILED_ERROR_CODE;
    }
}
