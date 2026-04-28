package com.swd.ljdw.user.entity.pojo.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * 基础请求参数， be a father
 * @author saiuna
 */
@Data
@ToString
public class BaseReq {

    /**数量*/
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;

    /**页码*/
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间", example = "2022-04-01")
    private String startDate;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间", example = "2022-04-30")
    private String endDate;

    @ApiModelProperty(value = "偏移量")
    private Integer offset;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "组织id")
    private Long entId;

    public int getOffset(){
        return (pageIndex - 1) * pageSize;
    }

}
