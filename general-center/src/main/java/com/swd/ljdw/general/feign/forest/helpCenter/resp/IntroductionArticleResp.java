package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author xJh
 * @date 2026/1/21
 **/
@Data
public class IntroductionArticleResp {

    @ApiModelProperty(value = "文章ID", example = "10001")
    private Integer articleId;

    @ApiModelProperty(value = "文章标题", example = "如何添加设备")
    private String articleTitle;

    @ApiModelProperty(value = "是否强制提醒")
    private Boolean isPrompted;

    @ApiModelProperty(value = "文章内容")
    private String content;

    @ApiModelProperty(value = "图片视频资源列表")
    private List<MediaResourceDto> images;
}
