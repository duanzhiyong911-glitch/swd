package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 根据菜单获取文章列表响应
 *
 * @author xJh
 * @since 2026/1/15
 */
@Data
@ApiModel(description = "根据菜单获取文章列表响应")
public class ArticleByMenuResp {


    @ApiModelProperty(value = "总数量", example = "30")
    private Integer total;

    @ApiModelProperty(value = "文章列表")
    public List<ArticleByMenuDto> list;

    @ApiModel(description = "文章列表实体")
    @Data
    public static class ArticleByMenuDto{

        @ApiModelProperty(value = "文章类型：1-常见问题，2-使用手册，3-功能介绍", example = "1")
        private Integer type;

        @ApiModelProperty(value = "文章ID", example = "10001")
        private Integer articleId;

        @ApiModelProperty(value = "文章标题", example = "如何添加设备")
        private String articleTitle;


    }


}
