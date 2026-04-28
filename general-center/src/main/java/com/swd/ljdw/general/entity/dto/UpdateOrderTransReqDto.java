package com.swd.ljdw.general.entity.dto;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/22
 */
@Data
@ApiModel("更新翻译请求实体")
public class UpdateOrderTransReqDto {
    @ApiModelProperty(value = "翻译主键", required = true)
    @NotNull(message = "id must not be null")
    private Long id;
    @ApiModelProperty("英语")
    private String en;
    @ApiModelProperty("中文")
    private String cn;
    @ApiModelProperty("繁体中文")
    private String hk;
    @ApiModelProperty("阿拉伯语")
    private String ar;
    @ApiModelProperty("德语")
    private String de;
    @ApiModelProperty("西班牙语")
    private String es;
    @ApiModelProperty("波斯语")
    private String fa;
    @ApiModelProperty("法语")
    private String fr;
    @ApiModelProperty("印尼语")
    private String yn;
    @ApiModelProperty("意大利语")
    private String it;
    @ApiModelProperty("葡萄牙语")
    private String pt;
    @ApiModelProperty("俄语")
    private String ru;
    @ApiModelProperty("越南语")
    private String vi;
    @ApiModelProperty("孟加拉语")
    private String bn;
    @ApiModelProperty("希伯来语")
    private String he;
    @ApiModelProperty("荷兰语")
    private String nl;
    @ApiModelProperty("土耳其语")
    private String tr;
    @ApiModelProperty(value = "印地语")
    private String hindi;
    @ApiModelProperty(value = "格鲁吉亚语")
    private String geo;
}
