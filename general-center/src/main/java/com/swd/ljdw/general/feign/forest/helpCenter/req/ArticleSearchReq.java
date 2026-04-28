package com.swd.ljdw.general.feign.forest.helpCenter.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 搜索文章请求参数
 *
 * @author xJh
 * @since 2026/1/15
 */
@ApiModel(description = "搜索文章请求参数")
@Data
@EqualsAndHashCode(callSuper = false)
public class ArticleSearchReq  extends HelpCenterComReq{

    @ApiModelProperty(value = "文章类型")
    private Integer type;

    @ApiModelProperty(value = "标题ID（与文章标题二选一）", example = "100")
    private Integer titleId;


    @ApiModelProperty(value = "文章标题关键词（与标题ID二选一）", example = "设备管理")
    private String articleTitle;

}
