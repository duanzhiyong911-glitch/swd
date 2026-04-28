package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 文章搜索结果响应
 *
 * @author xJh
 * @since 2026/1/15
 */
@ApiModel(description = "文章搜索结果响应")
@Data
public class ArticleSearchResp {
    
    @ApiModelProperty(value = "文章类型", example = "1")
    private Integer type;

    @ApiModelProperty(value = "文章标题", example = "如何添加设备")
    private String articleTitle;

    @ApiModelProperty(value = "文章ID", example = "10001")
    private Integer articleId;

    @ApiModelProperty(value = "封面图片URL", example = "https://example.com/cover.jpg")
    private String coverUrl;

    @ApiModelProperty(value = "视频URL", example = "https://example.com/video.mp4")
    private String videoUrl;
}
