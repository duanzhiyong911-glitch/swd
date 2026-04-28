package com.swd.ljdw.commons.util;

import com.swd.ljdw.commons.constant.ErrorType;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.result.JsonResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.Objects;
import java.util.function.Function;

/**
 * The type Json response util.
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -07-18 09:46:17
 */
public class JsonResponseUtil {
    private JsonResponseUtil(){}

    /**
     * 成功，无数据
     *
     * @param <T>       the type parameter
     * @return          the json result
     */
    public static <T> JsonResult<T> succ() {
        return succ(null);
    }

    /**
     * 成功，有数据
     *
     * @param <T>       the type parameter
     * @param data      the data
     * @return          the json result
     */
    public static <T> JsonResult<T> succ(T data) {
        return succ(data, null);
    }

    /**
     * 成功，有数据-- 带总数量
     *
     * @param <T>       the type parameter
     * @param data      the data
     * @param total     the total
     * @return          the json result
     */
    public static <T> JsonResult<T> succ(T data, Integer total) {
        return succ(data, total, null, null);
    }

    /**
     * 成功，有分页数据-- 带总数量-及分页
     *
     * @param <T>       the type parameter
     * @param data      the data
     * @param total     the total
     * @param page      the page
     * @return          the json result
     */
    public static <T> JsonResult<T> succ(T data, Integer total, CommonBaseReq page) {
        return succ(data, total, page.getPageIndex(), page.getPageSize());
    }

    /**
     * 成功，有分页数据-- 带总数量-及分页
     *
     * @param <T>       the type parameter
     * @param data      the data
     * @param total     the total
     * @param pageIndex the page index
     * @param pageSize  the page size
     * @return          the json result
     */
    public static <T> JsonResult<T> succ(T data, Integer total, Integer pageIndex, Integer pageSize ) {
        return new JsonResult<>(ResponseCode.SUCC, ResponseCode.SUCC_CODE, null, null, data, null, total, pageIndex, pageSize);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @return          json result
     */
    public static <T> JsonResult<T> fail() {
        return new JsonResult<>(ResponseCode.FAIL);
    }
    
    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorTranslateCode errorTranslateCode) {
        return fail(errorTranslateCode.getErrorCode(), errorTranslateCode.getTransCode(), errorTranslateCode.getErrorDesc(), null, null);
    }
    
    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorTranslateCode errorTranslateCode, T data) {
        return fail(errorTranslateCode.getErrorCode(), errorTranslateCode.getTransCode(), errorTranslateCode.getErrorDesc(), data, null);
    }
    
    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param msg       错误信息
     * @return          json result
     */
    public static <T> JsonResult<T> fail(String msg) {
        return new JsonResult<>(ResponseCode.FAIL, msg);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorType the errorType
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorType errorType) {
        return fail(errorType, null);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorType the errorType
     * @param transCode the transCode
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorType errorType, String transCode) {
        return fail(errorType, transCode, null);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorType the errorType
     * @param transCode the transCode
     * @param defaultMsg the defaultMsg
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorType errorType, String transCode, String defaultMsg) {
        return fail(errorType, transCode, defaultMsg, null);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorType the errorType
     * @param data      the data
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorType errorType, T data) {
        return fail(errorType, null, data);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorType the errorType
     * @param transCode the transCode
     * @param data      the data
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorType errorType, String transCode, T data) {
        return fail(errorType, transCode, null, data);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorType the errorType
     * @param transCode the transCode
     * @param data      the data
     * @return          json result
     */
    public static <T> JsonResult<T> fail(ErrorType errorType, String transCode, String defaultMsg, T data) {
        return fail(errorType.getErrorCode(), StringUtils.isBlank(transCode) ? errorType.getTransCode() : transCode,
                StringUtils.isBlank(defaultMsg) ? errorType.getErrorDesc() : defaultMsg, data, null);
    }
    
    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorCode the errorCode
     * @param transCode the transCode
     * @param errorDesc the errorDesc
     * @return          json result
     */
    public static <T> JsonResult<T> fail(String errorCode, String transCode, String errorDesc) {
        return new JsonResult<>(ResponseCode.FAIL, errorCode, transCode, errorDesc, null, null, null, null, null);
    }
    
    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorCode the errorCode
     * @param transCode the transCode
     * @param errorDesc the errorDesc
     * @param data      the data
     * @return          json result
     */
    public static <T> JsonResult<T> fail(String errorCode, String transCode, String errorDesc, T data, T errData) {
        return new JsonResult<>(ResponseCode.FAIL, errorCode, transCode, errorDesc, data, errData, null, null, null);
    }

    /**
     * 失败
     *
     * @param <T>       the data type parameter
     * @param errorCode the errorCode
     * @param transCode the transCode
     * @param errorDesc the errorDesc
     * @param data      the data
     * @param errData   the errData
     * @param dialog    the dialog
     * @return          json result
     */
    public static <T> JsonResult<T> fail(String errorCode, String transCode, String errorDesc, T data, T errData, Boolean dialog) {
        return new JsonResult<>(ResponseCode.FAIL, errorCode, transCode, errorDesc, data, errData, null, null, null, dialog);
    }

    public static <T,R> JsonResult<R> of(JsonResult<T> source, Function<T, R> convertor) {
        JsonResult<R> target = new JsonResult<>();
        BeanUtils.copyProperties(source, target, "data");
        R data = Objects.isNull(source.getData()) ? null : convertor.apply(source.getData());
        target.setData(data);
        return target;
    }

    public static boolean isFail(Integer ret) {
        return !Objects.equals(ret, ResponseCode.SUCC);
    }
}
