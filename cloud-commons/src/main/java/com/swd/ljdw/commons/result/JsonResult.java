package com.swd.ljdw.commons.result;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Json响应
 *
 * @author Leon
 * 2018年5月23日 下午4:55:17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Accessors(chain = true)
public class JsonResult<T> extends BaseResult<T> {

    @ApiModelProperty(value = "分页记录总数")
    public Integer total;

    @ApiModelProperty(value = "分页大小")
    public Integer pageSize;

    @ApiModelProperty(value = "页码")
    public Integer pageIndex;

    public JsonResult(Integer ret) {
        this(ret,null);
    }

    public JsonResult(Integer ret, String msg) {
        this(ret, null, null, msg, null , null, null, null, null);
    }

    public JsonResult(Integer ret, String code, String transCode, String msg, T data, T errData, Integer total, Integer pageIndex, Integer pageSize) {
        super(ret, code, transCode, msg, data, errData);
        this.total = total;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }

    public JsonResult(Integer ret, String code, String transCode, String msg, T data, T errData, Integer total, Integer pageIndex, Integer pageSize, Boolean dialog) {
        super(ret, code, transCode, msg, data, errData, dialog);
        this.total = total;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
    }
}
