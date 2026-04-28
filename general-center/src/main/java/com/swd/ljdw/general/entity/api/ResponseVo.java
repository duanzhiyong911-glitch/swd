package com.swd.ljdw.general.entity.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * <b>仅用于旧B端openApi或者旧B端定制Api。SAAS新增的接口不应使用此类</b>
 * @Description 公共返参
 * @Author ZCone
 * @Since 2022/5/21 16:05
 * @see BusinessCodeEnum
 * @see EErrorType
 */
@Deprecated
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ResponseVo {

    /**
     * 结果
     */
    private Integer ret;
    /**
     * 错误代码
     */
    private String code;
    /**
     * 错误消息
     */
    private String msg;
    /**
     * 结果
     */
    private Object data;
    /**
     * 分页记录总数
     */
    private Integer total;
    /**
     * 页码
     */
    private Integer pageIndex;
    /**
     * 分页大小
     */
    private Integer pageSize;


    private ResponseVo(Integer ret) {
        this.ret = ret;
    }

    private ResponseVo(Object data, Integer ret) {
        this.data = data;
        this.ret = ret;
    }

    private ResponseVo(Integer ret, String code, String msg) {
        this.msg = msg;
        this.code = code;
        this.ret = ret;
    }

    public ResponseVo(Integer ret, String code, String msg, Object data) {
        this.ret = ret;
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public ResponseVo(Integer ret, Object data, Integer total, Integer pageIndex, Integer pageSize) {
        this.ret = ret;
        this.data = data;
        this.total = total;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }

    public ResponseVo(Integer ret, Object data, Integer total) {
        this.ret = ret;
        this.data = data;
        this.total = total;
    }

    /**
     * 成功，无数据
     */
    public static ResponseVo success() {
        return new ResponseVo(ResponseCode.SUCC);
    }

    /**
     * 成功，有数据
     */
    public static ResponseVo success(Object data) {
        return new ResponseVo(data, ResponseCode.SUCC);
    }

    /**
     * 成功，有数据，带总数
     */
    public static ResponseVo success(Object data, Integer total) {
        return new ResponseVo(ResponseCode.SUCC, data, total);
    }

    /**
     * 成功，有数据，带分页
     */
    public static ResponseVo success(Object data, Integer total, Integer pageIndex, Integer pageSize) {
        return new ResponseVo(ResponseCode.SUCC, data, total, pageIndex, pageSize);
    }

    public static ResponseVo fail(String code, String msg) {
        return fail(code, msg, null);
    }

    /**
     * 失败
     */
    public static ResponseVo fail(String code, String msg, Object data) {
        return new ResponseVo(ResponseCode.FAIL, code, msg, data);
    }

    public static ResponseVo fail(EErrorType apiErrorType) {
        return fail(apiErrorType, null);
    }

    /**
     * 失败
     *
     * @param apiErrorType
     * @param data
     * @return
     */
    public static ResponseVo fail(EErrorType apiErrorType, Object data) {
        return new ResponseVo(ResponseCode.FAIL, apiErrorType.getCode(), apiErrorType.getEnumName(), data);
    }
}
