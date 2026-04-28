package com.swd.ljdw.general.feign.forest.helpCenter.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 帮助中心通用请求参数
 *
 * @author xJh
 * @since  2026/1/16
 */
@ApiModel(description = "帮助中心通用请求参数")
@Data
public class HelpCenterComReq {

    @ApiModelProperty(value = "客户端类型", required = true, example = "2")
    private Integer clientType;

    @ApiModelProperty(value = "语言：cn-中文，en-英文", required = true, example = "cn")
    private String lang;
}
