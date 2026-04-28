package com.swd.ljdw.commons.result;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Objects;

/**
 * Json响应
 *
 * @author Leon
 * 2018年5月23日 下午4:55:17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class JsonApiResult<T> extends BaseResult<T> {

    @ApiModelProperty(value = "分页记录总数")
    public Integer total;

    @ApiModelProperty(value = "分页大小")
    public Integer pageSize;

    @ApiModelProperty(value = "页码")
    public Integer pageIndex;
    
//    @ApiModelProperty(value = "api的报错实体")
//    public T errorData;

    /**
     * TODO 这个参数 ，只有这个接口用到：/getShareHistoryTrajectory，和前端确认看是否可以去掉或者放到业务实体中
     */
//    @ApiModelProperty(value = "分享token")
//    private String shareToken;

    /**
     * TODO 这个参数 ，只有这个接口用到：/abroad/getList，和前端确认看是否可以去掉
     */
//    @ApiModelProperty("滚动id")
//    public String indexId;


    public JsonApiResult() {
    }
    public JsonApiResult(Integer ret, String msg) {
        super(ret, null, null, msg, null , null);
    }

    public JsonApiResult(Integer ret) {
        super(ret,null,null,null,null, null);
    }

    public JsonApiResult(Integer ret, String code, String transCode, String msg, T data, T errData, Integer total, Integer pageIndex, Integer pageSize
//            , String indexId
    ) {
        super(ret,code,transCode,msg,data, errData);
        this.total = total;
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
//        this.indexId = indexId;
    }


}
