package com.swd.ljdw.location.feign.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * key 查询
 * @author: saiuna
 * @Date: 2021/1/12  13:42
 */
@Data
public class GeokeyReqDto {

    @ApiModelProperty(value = "用户账号")
    private String userName;

    @ApiModelProperty(value = "客户端类型")
    private Integer clientType;

    @ApiModelProperty(value = "key名称")
    private String name;

    @ApiModelProperty(value = "平台代码")
    private Integer platformCode;

    @ApiModelProperty(value = "是否停用")
    private Boolean stop;

    @ApiModelProperty(value = "Key的归属平台：1、腾讯；2、谷歌；3、百度；4、其它平台;5、PICKPOINT")
    private Integer addressParsePlatform;

    @ApiModelProperty(value = "1定制,0非定制")
    private Integer custom;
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

    @ApiModelProperty(value = "用户id")
    private Long userId;


}
