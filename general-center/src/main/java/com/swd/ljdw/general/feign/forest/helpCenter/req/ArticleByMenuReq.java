package com.swd.ljdw.general.feign.forest.helpCenter.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 根据菜单获取文章列表请求参数
 *
 * @author xJh
 * @since 2026/1/15
 */
@Data
@ApiModel(description = "根据菜单获取文章列表请求参数")
public class ArticleByMenuReq extends HelpCenterComReq {

    @ApiModelProperty(value = "SAAS 菜单ID，二级菜单", required = true, example = "1001")
    private Integer menuId;

    @ApiModelProperty(value = "SAAS 菜单ID，一级菜单", required = true, example = "1001")
    private Integer parentMenuId;

    @ApiModelProperty(value = "分页", required = true, example = "1")
    private Integer pageIndex;

    @ApiModelProperty(value = "分页(帮助中心使用）", required = false, example = "1")
    private Integer pageNum;

    @ApiModelProperty(value = "文章类型;1:常见问题，2:使用手册，3:功能介绍")
    private Integer type;

    @ApiModelProperty(value = "分页大小", required = true, example = "20")
    private Integer pageSize;

    @ApiModelProperty(value = "文章标题（可选，用于过滤）", example = "如何使用设备管理")
    private String articleTitle;

}
