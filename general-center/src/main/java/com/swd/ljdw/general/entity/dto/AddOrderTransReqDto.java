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
@ApiModel("新增指令翻译请求实体")
public class AddOrderTransReqDto {
    @ApiModelProperty(value = "英语", required = true)
    @NotNull(message = "en must not be null")
    private String en;
    @ApiModelProperty(value = "中文",  required = true)
    @NotNull(message = "cn must not be null")
    private String cn;
    @ApiModelProperty(value = "繁体中文", required = true)
    @NotNull(message = "hk must not be null")
    private String hk;
    @ApiModelProperty(value = "阿拉伯语", required = true)
    @NotNull(message = "ar must not be null")
    private String ar;
    @ApiModelProperty(value = "德语", required = true)
    @NotNull(message = "de must not be null")
    private String de;
    @ApiModelProperty(value = "西班牙语", required = true)
    @NotNull(message = "es must not be null")
    private String es;
    @ApiModelProperty(value = "波斯语", required = true)
    @NotNull(message = "fa must not be null")
    private String fa;
    @ApiModelProperty(value = "法语", required = true)
    @NotNull(message = "fr must not be null")
    private String fr;
    @ApiModelProperty(value = "印尼语", required = true)
    @NotNull(message = "yn must not be null")
    private String yn;
    @ApiModelProperty(value = "意大利语", required = true)
    @NotNull(message = "it must not be null")
    private String it;
    @ApiModelProperty(value = "葡萄牙语", required = true)
    @NotNull(message = "pt must not be null")
    private String pt;
    @ApiModelProperty(value = "俄语", required = true)
    @NotNull(message = "ru must not be null")
    private String ru;
    @ApiModelProperty(value = "越南语", required = true)
    @NotNull(message = "vi must not be null")
    private String vi;
    @ApiModelProperty(value = "孟加拉语", required = true)
    @NotNull(message = "bn must not be null")
    private String bn;
    @ApiModelProperty(value = "希伯来语", required = true)
    @NotNull(message = "he must not be null")
    private String he;
    @ApiModelProperty(value = "荷兰语", required = true)
    @NotNull(message = "nl must not be null")
    private String nl;
    @ApiModelProperty(value = "土耳其语", required = true)
    @NotNull(message = "tr must not be null")
    private String tr;

    //改语言暂时不用，去除校验
    @Deprecated
    @ApiModelProperty(value = "印地语", required = true)
//    @NotNull(message = "hindi must not be null")
    private String hindi;
    @ApiModelProperty(value = "格鲁吉亚语", required = true)
    @NotNull(message = "geo must not be null")
    private String geo;
}
