package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 基础请求参数， 以此为准，统一基础请求参数
 * @author: saiuna
 * @Date: 2021/1/21  15:10
 */
@Data
public class CommonBaseReqDto implements Serializable {

    private static final long serialVersionUID = -3744497432845171539L;
    /**数量*/
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;

    /**页码*/
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;

    /**开始时间*/
    @ApiModelProperty(value = "开始时间")
    private String startTime;

    /**结束时间*/
    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(hidden = true)
    private Integer offset;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户Id")
    private Long userId;

    /**语言*/
    @ApiModelProperty(value = "语言")
    private String lang;

    private String commonSearch;

    public CommonBaseReqDto() {
    }

}
