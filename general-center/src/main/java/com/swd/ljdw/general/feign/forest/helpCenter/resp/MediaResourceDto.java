package com.swd.ljdw.general.feign.forest.helpCenter.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xJh
 * @since  2026/1/26
 **/
@ApiModel(description = "媒体资源信息")
@Data
public class MediaResourceDto {

    @ApiModelProperty(value = "文件类型")
    private Integer fileType;

    @ApiModelProperty(value = "资源URL", example = "https://example.com/image.jpg")
    private String fileUrl;

    @ApiModelProperty(value = "展示位置：1-封面，2-正文", example = "1")
    private Integer position;

    @ApiModelProperty(value = "同一位置下的排序", example = "1")
    private Integer sortNum;
}
