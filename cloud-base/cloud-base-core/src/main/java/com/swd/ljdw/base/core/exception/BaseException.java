package com.swd.ljdw.base.core.exception;

import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

/**
 * 基础异常
 *
 * @author Leon
 * 2017年2月24日 下午4:54:56
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BaseException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    /** 翻译编码 */
    private String transCode;
    /** 错误编码 */
    private String errorCode;
    /** 数据 */
    private Object errorData;

    private Boolean dialog = Boolean.FALSE;

    public BaseException() {
    }

    public BaseException(ErrorType errorType) {
        this(errorType, null);
    }

    public BaseException(ErrorType errorType, String transCode) {
        this(errorType, transCode, null);
    }

    public BaseException(ErrorType errorType, String transCode, String defaultMsg) {
        this(errorType, transCode, defaultMsg, null);
    }

    public BaseException(ErrorType errorType, Object errorData) {
        this(errorType, null, errorData);
    }

    public BaseException(ErrorType errorType, String transCode, Object errorData) {
        this(errorType, transCode, null, errorData);
    }

    public BaseException(ErrorType errorType, String transCode, String defaultMsg, Object errorData) {
        super(StringUtils.isBlank(defaultMsg) ? errorType.getErrorDesc() : defaultMsg);
        this.errorCode = errorType.getErrorCode();
        this.transCode = StringUtils.isBlank(transCode) ? errorType.getTransCode() : transCode;
        this.errorData = errorData;
    }

    public BaseException(String transCode, String errorCode, String defaultMsg, Object errorData) {
        super(defaultMsg);
        this.errorCode = errorCode;
        this.transCode = transCode;
        this.errorData = errorData;
    }
    
    public BaseException(ErrorTranslateCode errorTranslateCode) {
        this(errorTranslateCode, Boolean.FALSE);
    }

    public BaseException(ErrorTranslateCode errorTranslateCode, Boolean dialog) {
        this(errorTranslateCode, null, dialog);
    }
    
    public BaseException(ErrorTranslateCode errorTranslateCode, Object errorData, Boolean dialog) {
        super(errorTranslateCode.getErrorDesc());
        this.errorCode = errorTranslateCode.getErrorCode();
        this.transCode = errorTranslateCode.getTransCode();
        this.errorData = errorData;
        this.dialog = dialog;
    }
}
