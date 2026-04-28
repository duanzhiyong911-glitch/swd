package com.swd.ljdw.general.entity.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2024/1/8
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("指令翻译配置页面查询接口请求实体")
public class GetOrderTransReqDto extends TimeRangePageDto {
    @ApiModelProperty("翻译编码")
    private String transCode;
    @ApiModelProperty("语言")
    private String lang;
    @ApiModelProperty("查询文本前缀")
    private String prefix;
}
