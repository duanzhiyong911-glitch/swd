package com.swd.ljdw.function.pack.entity.pojo.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 上传返回
 * @author icxx
 */
@Data
public class UploadResponseDTO {
    /**
     * 文件名
     */
    @ApiModelProperty(value = "文件名")
    private String fileName;
    /**
     * oss的key
     */
    @ApiModelProperty(value = "oss的key")
    private String objectKey;
    /**
     * 访问链接
     */
    @ApiModelProperty(value = "访问链接")
    private String viewUrl;
}
