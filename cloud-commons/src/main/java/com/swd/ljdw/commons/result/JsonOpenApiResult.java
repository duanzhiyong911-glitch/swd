package com.swd.ljdw.commons.result;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description JsonOpenApiResult
 * @Author wangyi
 * @Date 2025-02-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class JsonOpenApiResult<T> extends BaseResult<T> {
    @ApiModelProperty(value = "分页记录总数")
    public Integer total;
    
    public JsonOpenApiResult() {
    }
    public JsonOpenApiResult(Integer ret, String msg) {
        super(ret, null, null, msg, null , null);
    }
    
    public JsonOpenApiResult(Integer ret) {
        super(ret,null,null,null,null, null);
    }
    
    public JsonOpenApiResult(Integer ret, String code, String transCode, String msg, T data, T errData, Integer total) {
        super(ret,code,transCode,msg,data, errData);
        this.total = total;
    }
}
