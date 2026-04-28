package com.swd.ljdw.base.core.util;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.Objects;

/**
 * 断言
 *
 * @author Leon
 * 2013-10-15 上午10:41:45
 */
public abstract class Assert {
    
    /**
     * 非空集合断言
     *
     * @param collect 集合
     * @param errorTranslateCode 错误码
     * @throws BaseException 指定集合为空集合时抛出
     */
    public static void notEmptyCollect(Collection<?> collect, ErrorTranslateCode errorTranslateCode) {
        if (CollectionUtils.isEmpty(collect)) {
            throw new BaseException(errorTranslateCode);
        }
    }
    /**
     * 非空集合断言
     *
     * @param collect 集合
     * @param errorType 错误码
     * @throws BaseException 指定集合为空集合时抛出
     */
    public static void notEmptyCollect(Collection<?> collect, ErrorType errorType) {
        notEmptyCollect(collect, errorType, null);
    }

    /**
     * 集合最大数量限制
     * @param collect
     * @param errorTranslateCode
     * @param maxSize
     */
    public static void maxSizeLimitCollect(Collection<?> collect, ErrorTranslateCode errorTranslateCode, Integer maxSize) {
        if (CollectionUtils.isNotEmpty(collect) && collect.size() > maxSize){
            if (CollectionUtils.isEmpty(collect)) {
                throw new BaseException(errorTranslateCode.getTransCode(), errorTranslateCode.getErrorCode(), String.format(errorTranslateCode.getErrorDesc(), maxSize), null);
            }
        }
    }

    /**
     * 非空集合断言
     *
     * @param collect 集合
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @throws BaseException 指定集合为空集合时抛出
     */
    public static void notEmptyCollect(Collection<?> collect, ErrorType errorType, String transCode) {
        notEmptyCollect(collect, errorType, transCode, null);
    }

    /**
     * 非空集合断言
     *
     * @param collect 集合
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @param defaultMsg 默认提示语
     * @throws BaseException 指定集合为空集合时抛出
     */
    public static void notEmptyCollect(Collection<?> collect, ErrorType errorType, String transCode, String defaultMsg) {
        if (CollectionUtils.isEmpty(collect)) {
            throw new BaseException(errorType, transCode, defaultMsg);
        }
    }

    /**
     * 非null断言
     *
     * @param object 对象
     * @param errorType 错误码
     * @throws BaseException 指定对象为<code>null</code>时抛出
     */
    public static void notNull(Object object, ErrorType errorType) {
        notNull(object, errorType, null);
    }

    /**
     * 非null断言
     *
     * @param object 对象
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @throws BaseException 指定对象为<code>null</code>时抛出
     */
    public static void notNull(Object object, ErrorType errorType, String transCode) {
        notNull(object, errorType, transCode, null);
    }

    /**
     * 非null断言
     *
     * @param object 对象
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @param defaultMsg 默认提示语
     * @throws BaseException 指定对象为<code>null</code>时抛出
     */
    public static void notNull(Object object, ErrorType errorType, String transCode, String defaultMsg) {
        if (Objects.isNull(object)) {
            throw new BaseException(errorType, transCode, defaultMsg);
        }
    }
    
    /**
     * 非null断言
     *
     * @param object 对象
     * @param errorTranslateCode 错误枚举
     * @throws BaseException 指定对象为<code>null</code>时抛出
     */
    public static void notNull(Object object, ErrorTranslateCode errorTranslateCode) {
        if (Objects.isNull(object)) {
            throw new BaseException(errorTranslateCode);
        }
    }

    /**
     * 字符串有长度断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @throws BaseException 指定字符串为<code>null</code>或长度为0时抛出
     */
    public static void hasLength(String text, ErrorType errorType) {
        hasLength(text, errorType, null);
    }
    
    /**
     * 字符串有长度断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @throws BaseException 指定字符串为<code>null</code>或长度为0时抛出
     */
    public static void hasLength(String text, ErrorTranslateCode errorType) {
        if (Objects.isNull(text) || text.isEmpty()) {
            throw new BaseException(errorType);
        }
    }

    /**
     * 字符串有长度断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @throws BaseException 指定字符串为<code>null</code>或长度为0时抛出
     */
    public static void hasLength(String text, ErrorType errorType, String transCode) {
        hasLength(text, errorType, transCode, null);
    }

    /**
     * 字符串有长度断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @param defaultMsg 默认提示语
     * @throws BaseException 指定字符串为<code>null</code>或长度为0时抛出
     */
    public static void hasLength(String text, ErrorType errorType, String transCode, String defaultMsg) {
        if (Objects.isNull(text) || text.isEmpty()) {
            throw new BaseException(errorType, transCode, defaultMsg);
        }
    }

    /**
     * 字符串有长度断言
     *
     * @param text 字符串
     * @param transCode 翻译编码
     * @param defaultMsg 默认提示语
     * @throws BaseException 指定字符串为<code>null</code>或长度为0时抛出
     */
    public static void hasLength(String text, String transCode, String errorCode, String defaultMsg, Object errorData) {
        if (Objects.isNull(text) || text.isEmpty()) {
            throw new BaseException(transCode, errorCode ,defaultMsg, errorData);
        }
    }

    /**
     * 非null断言
     *
     * @param object 对象
     * @param transCode 翻译编码
     * @param defaultMsg 默认提示语
     * @throws BaseException 指定对象为<code>null</code>时抛出
     */
    public static void notNull(Object object, String transCode, String errorCode, String defaultMsg, Object errorData) {
        if (Objects.isNull(object)) {
            throw new BaseException(transCode, errorCode ,defaultMsg, errorData);
        }
    }



    /**
     * 字符串非空白断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @throws BaseException 指定字符串为<code>null</code>或长度为0或仅有空白字符时抛出
     */
    public static void isNotBank(String text, ErrorType errorType) {
        isNotBank(text, errorType, null);
    }

    /**
     * 字符串非空白断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @throws BaseException 指定字符串为<code>null</code>或长度为0或仅有空白字符时抛出
     */
    public static void isNotBank(String text, ErrorType errorType, String transCode) {
        isNotBank(text, errorType, transCode, null);
    }

    /**
     * 字符串非空白断言
     *
     * @param text 字符串
     * @param errorType 错误码
     * @param transCode 翻译编码
     * @param defaultMsg 默认提示语
     * @throws BaseException 指定字符串为<code>null</code>或长度为0或仅有空白字符时抛出
     */
    public static void isNotBank(String text, ErrorType errorType, String transCode, String defaultMsg) {
        if (StringUtils.isBlank(text)) {
            throw new BaseException(errorType, transCode, defaultMsg);
        }
    }
}
