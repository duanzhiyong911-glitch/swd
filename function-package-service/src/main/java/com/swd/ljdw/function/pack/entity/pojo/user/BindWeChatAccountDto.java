package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BindWeChatAccountDto {
    @ApiModelProperty("微信")
    private String code;
    @ApiModelProperty("语言")
    private String lang;
}
