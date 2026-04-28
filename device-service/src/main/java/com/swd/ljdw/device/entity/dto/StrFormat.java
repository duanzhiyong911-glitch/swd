package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/28
 */
@Data
@ApiModel("字符串格式化实体")
public class StrFormat {
    @ApiModelProperty(value = "固定长度", required = true)
    private Integer len;
    @ApiModelProperty("前填充符， 与后填充符二选一")
    private String pre;
    @ApiModelProperty("后填充符， 与前填充符二选一")
    private String post;
}
