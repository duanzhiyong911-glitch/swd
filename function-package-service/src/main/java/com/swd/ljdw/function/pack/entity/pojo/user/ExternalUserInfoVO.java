package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ExternalUserInfoVO {
    @ApiModelProperty(value = "token（v1.7）")
    private String token;
    @ApiModelProperty(value = "是否绑定手机号 0：否 1：是（v1.7）")
    private Integer boundPhoneNumberFlag;
    @ApiModelProperty(value = "微信或苹果的唯一id")
    private String unionid;
}
