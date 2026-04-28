package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/28
 */
@Data
@ApiModel("数组格式化实体")
public class ArrFormat {
    @ApiModelProperty("开始符")
    private String open;
    @ApiModelProperty("结束符")
    private String close;
    @ApiModelProperty("分隔符")
    private String separator;
}
