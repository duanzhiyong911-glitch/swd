package com.swd.ljdw.general.feign.forest.helpCenter.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 获取文章详情请求参数
 *
 * @author xJh
 * @since 2026/1/15
 */
@ApiModel(description = "获取文章详情请求参数")
@Data
public class ArticleDetailReq  {

    @ApiModelProperty(value = "文章ID", required = true, example = "10001")
    private Integer articleId;

}
