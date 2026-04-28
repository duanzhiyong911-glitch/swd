package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 文章详情响应
 *
 * @author xJh
 * @since  2026/1/15
 */
@ApiModel(description = "文章详情响应")
@Data
public class ArticleDetailResp {

    @ApiModelProperty(value = "文章标题", example = "如何添加设备")
    private String articleTitle;

    @ApiModelProperty(value = "正文内容（HTML格式）", example = "<p>这是文章内容...</p>")
    private String content;

    @ApiModelProperty(value = "图片视频资源列表")
    private List<MediaResourceDto> images;

}
