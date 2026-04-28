package com.swd.ljdw.general.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 图片公共类上传返回实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageCommonUploadVO {

    @ApiModelProperty(value = "图片路径")
    private String imagePath;

    @ApiModelProperty(value = "图片链接（私有图片链接有时效性,默认8小时）")
    private String url;

    @ApiModelProperty(value = "文件名称")
    private String fileName;
}
