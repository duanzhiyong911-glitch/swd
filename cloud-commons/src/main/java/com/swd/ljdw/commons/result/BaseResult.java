package com.swd.ljdw.commons.result;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 统一返回格式
 *
 * @param <T> the type parameter
 * @author icxx
 * @version V1.0
 * @since 2021 -05-07 16:29:04
 */
@Getter
@Setter
@NoArgsConstructor
@ApiModel(value = "接口通用返回对象", description = "接口通用返回对象")
public class BaseResult<T> {

    @ApiModelProperty(value = "系统时间戳")
    public Long time;

    @ApiModelProperty(value = "结果编码，1：成功，0：失败")
    private Integer ret;

    @ApiModelProperty(value = "code码")
    private String code;

    @ApiModelProperty(value = "翻译码", hidden = true)
    private String transCode;

    @ApiModelProperty(value = "错误消息")
    private String msg;

    @ApiModelProperty(value = "错误消息是否强提示")
    private Boolean dialog;

    @ApiModelProperty(value = "结果")
    private T data;

    @ApiModelProperty(value = "错误数据", hidden = true)
    private Object errData;

    @ApiModelProperty(value = "api的报错实体")
    public Object errorData;

    /**
     * Instantiates a new Result.
     *
     * @param ret  返回状态
     * @param code 返回编码
     * @param msg  返回消息
     * @param data 返回内容
     */
    public BaseResult(int ret, String code, String transCode, String msg, T data, T errData) {
        this(ret, code, transCode, msg, data, errData, Boolean.FALSE);
    }

    public BaseResult(int ret, String code, String transCode, String msg, T data, T errData, Boolean dialog) {
        this.ret = ret;
        this.code = code;
        this.transCode = transCode;
        this.msg = msg;
        this.data = data;
        this.errData = errData;
        this.time = System.currentTimeMillis();
        this.dialog = dialog;
    }
}