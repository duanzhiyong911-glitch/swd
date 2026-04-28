package com.swd.ljdw.general.feign.forest.helpCenter.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xJh
 * @since  2026/1/21
 *
 * 查询功能介绍文章 请求参数
 **/
@Data
@ApiModel(description = "查询功能介绍文章请求参数")
@EqualsAndHashCode(callSuper = false)
public class IntroductionArticleReq extends HelpCenterComReq {

    @ApiModelProperty(value = "SAAS 菜单ID，二级菜单", required = true, example = "1001")
    private Long menuId;

    @ApiModelProperty(value = "SAAS 菜单ID，一级菜单", required = true, example = "1001")
    private Long parentMenuId;

    @ApiModelProperty(value = "是否提示/推荐：1-是，0-否")
    private Boolean isPrompted;

    @ApiModelProperty(value = "用户id")
    private String userId;
}
