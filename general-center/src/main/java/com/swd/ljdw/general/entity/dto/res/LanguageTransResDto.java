package com.swd.ljdw.general.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LanguageTransResDto {
    @ApiModelProperty(value = "id", dataType = "java.lang.String")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "编码")
    private Integer code;
    @ApiModelProperty(value = "类型，cmd：指令文本国际化")
    private String type;
    @ApiModelProperty(value = "英语")
    private String en;
    @ApiModelProperty(value = "中文")
    private String cn;
    @ApiModelProperty(value = "繁体中文")
    private String hk;
    @ApiModelProperty(value = "阿拉伯语")
    private String ar;
    @ApiModelProperty(value = "德语")
    private String de;
    @ApiModelProperty(value = "西班牙语")
    private String es;
    @ApiModelProperty(value = "波斯语")
    private String fa;
    @ApiModelProperty(value = "法语")
    private String fr;
    @ApiModelProperty(value = "印尼语")
    private String yn;
    @ApiModelProperty(value = "意大利语")
    private String it;
    @ApiModelProperty(value = "葡萄牙语")
    private String pt;
    @ApiModelProperty(value = "俄语")
    private String ru;
    @ApiModelProperty(value = "越南语")
    private String vi;
    @ApiModelProperty(value = "孟加拉语")
    private String bn;
    @ApiModelProperty(value = "希伯来语")
    private String he;
    @ApiModelProperty(value = "荷兰语")
    private String nl;
    @ApiModelProperty(value = "土耳其语")
    private String tr;
    @ApiModelProperty(value = "波兰语")
    private String pl;
    @ApiModelProperty(value = "蒙古语")
    private String mn;
    @ApiModelProperty(value = "格鲁吉亚语")
    private String geo;
    @ApiModelProperty(value = "印地语")
    private String hindi;
    @ApiModelProperty(value = "罗马尼亚语")
    private String ro;
    @ApiModelProperty(value = "阿尔巴尼亚语")
    private String sq;
    @ApiModelProperty(value = "老挝语")
    private String lo;
    @ApiModelProperty(value = "阿姆哈拉语")
    private String am;
    @ApiModelProperty(value = "日语")
    private String ja;
    @ApiModelProperty(value = "韩语")
    private String ko;
    @ApiModelProperty(value = "缅甸语")
    private String my;
    @ApiModelProperty(value = "挪威语")
    private String no;
    @ApiModelProperty(value = "泰语")
    private String th;
}
