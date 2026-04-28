package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BindPhoneNumberVo {
    @ApiModelProperty(value = "是否设置密码 0：否 1：是")
    private Integer setPasswordFlag;
    @ApiModelProperty(value = "token")
    private String token;
}
